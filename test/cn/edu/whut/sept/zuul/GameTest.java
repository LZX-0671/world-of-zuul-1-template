package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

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
}
