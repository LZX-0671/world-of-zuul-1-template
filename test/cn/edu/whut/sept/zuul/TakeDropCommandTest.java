package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * take / drop 命令的单元测试，覆盖物品转移、异常提示与超重拒绝。
 */
class TakeDropCommandTest
{
    /**
     * 捕获执行某条命令时标准输出的辅助方法.
     */
    private String captureOutput(Game game, Command command)
    {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(output));
        try {
            game.processCommand(command);
        }
        finally {
            System.setOut(original);
        }
        return output.toString();
    }

    @Test
    void takeAndDropAreRecognisedCommands()
    {
        CommandWords words = new CommandWords();

        assertTrue(words.isCommand("take"));
        assertTrue(words.isCommand("drop"));
    }

    @Test
    void takeMovesItemFromRoomToPlayerBackpack()
    {
        Game game = new Game();

        String text = captureOutput(game, new Command("take", "lamp"));

        assertNull(game.getCurrentRoom().getItem("lamp"), "物品应从房间移除");
        assertNotNull(game.getPlayer().getItem("lamp"), "物品应进入玩家背包");
        assertEquals(3, game.getPlayer().getTotalWeight());
        assertTrue(text.contains("You took the lamp."));
    }

    @Test
    void takeMissingItemPrintsHint()
    {
        Game game = new Game();

        String text = captureOutput(game, new Command("take", "missing"));

        assertTrue(text.contains("There is no missing here."));
        assertEquals(0, game.getPlayer().getItems().size());
    }

    @Test
    void takeWithoutItemNamePrintsHint()
    {
        Game game = new Game();

        assertTrue(captureOutput(game, new Command("take", null)).contains("Take what?"));
    }

    @Test
    void dropMovesItemFromBackpackToRoom()
    {
        Game game = new Game();
        game.processCommand(new Command("take", "lamp"));

        String text = captureOutput(game, new Command("drop", "lamp"));

        assertNotNull(game.getCurrentRoom().getItem("lamp"), "物品应回到房间");
        assertNull(game.getPlayer().getItem("lamp"), "物品应从背包移除");
        assertEquals(0, game.getPlayer().getTotalWeight());
        assertTrue(text.contains("You dropped the lamp."));
    }

    @Test
    void dropMissingItemPrintsHint()
    {
        Game game = new Game();

        assertTrue(captureOutput(game, new Command("drop", "lamp"))
                .contains("You don't have a lamp."));
    }

    @Test
    void dropWithoutItemNamePrintsHint()
    {
        Game game = new Game();

        assertTrue(captureOutput(game, new Command("drop", null)).contains("Drop what?"));
    }

    @Test
    void overweightTakePrintsHintAndKeepsItemInRoom()
    {
        Game game = new Game();
        game.processCommand(new Command("go", "south"));
        game.processCommand(new Command("take", "laptop"));
        game.processCommand(new Command("take", "coffee"));
        game.processCommand(new Command("go", "north"));
        game.processCommand(new Command("take", "lamp"));
        game.processCommand(new Command("go", "east"));
        assertEquals(10, game.getPlayer().getTotalWeight());

        String text = captureOutput(game, new Command("take", "book"));

        assertTrue(text.contains("can't carry"), "超重时应给出提示");
        assertNotNull(game.getCurrentRoom().getItem("book"), "超重时物品应留在房间");
        assertNull(game.getPlayer().getItem("book"), "超重时物品不应进入背包");
        assertEquals(10, game.getPlayer().getTotalWeight(), "超重不应改变当前负重");
    }
}
