package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Game 类的单元测试，覆盖房间移动与房间历史记录行为。
 */
class GameTest
{
    /**
     * 成功移动到新房间时，应当把移动前的房间压入历史栈。
     */
    @Test
    void movingToAnotherRoomRecordsPreviousRoom()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        game.processCommand(new Command("go", "east"));

        assertNotSame(start, game.getCurrentRoom(), "移动后当前房间应当改变");
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
        assertEquals(1, game.getRoomHistorySize(), "移动时应记录上一个房间");
    }

    /**
     * 连续多次移动时，历史栈应逐次累加。
     */
    @Test
    void repeatedMovesAccumulateHistory()
    {
        Game game = new Game();

        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("go", "west"));

        assertEquals(2, game.getRoomHistorySize(), "每次成功移动都应记录一个历史房间");
    }

    /**
     * 移动失败（出口不存在）时不应污染历史栈。
     */
    @Test
    void blockedMoveDoesNotRecordHistory()
    {
        Game game = new Game();
        int before = game.getRoomHistorySize();

        game.processCommand(new Command("go", "north"));

        assertEquals(before, game.getRoomHistorySize(), "没有对应出口时不应记录历史");
    }

    /**
     * back 命令应回到移动前的房间，并消耗掉对应的历史记录。
     */
    @Test
    void backReturnsToPreviousRoom()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("back", null));

        assertSame(start, game.getCurrentRoom(), "back 应回到移动前所在的房间");
        assertEquals(0, game.getRoomHistorySize(), "回退后该条历史应被弹出");
    }

    /**
     * 连续多次移动后，可逐层回退到游戏起点。
     */
    @Test
    void backCanStepThroughSeveralRooms()
    {
        Game game = new Game();

        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("go", "west"));
        game.processCommand(new Command("back", null));
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());

        game.processCommand(new Command("back", null));
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        assertEquals(0, game.getRoomHistorySize());
    }

    /**
     * 在游戏起点执行 back 时，玩家位置不变并给出提示。
     */
    @Test
    void backAtStartKeepsPlayerInPlaceAndPrintsHint()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(output));
        try {
            game.processCommand(new Command("back", null));
        }
        finally {
            System.setOut(original);
        }

        assertSame(start, game.getCurrentRoom(), "起点处 back 不应改变当前房间");
        assertTrue(output.toString().contains("can't go back"), "应提示无法继续回退");
    }

    /**
     * back 必须已在命令表中注册，否则解析器无法识别。
     */
    @Test
    void backIsARecognisedCommand()
    {
        assertTrue(new CommandWords().isCommand("back"), "back 应被识别为合法命令");
    }
}
