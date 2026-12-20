package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * look 命令及房间初始物品配置的单元测试。
 */
class LookCommandTest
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
    void lookIsARecognisedCommand()
    {
        assertTrue(new CommandWords().isCommand("look"), "look 应被识别为合法命令");
    }

    @Test
    void lookPrintsRoomDescriptionExitsAndItems()
    {
        Game game = new Game();
        String text = captureOutput(game, new Command("look", null));

        assertTrue(text.contains("outside the main entrance of the university"));
        assertTrue(text.contains("Exits:"));
        assertTrue(text.contains("Items:"));
        assertTrue(text.contains("lamp"), "应展示房间内的 lamp 物件");
    }

    @Test
    void lookAfterMovingShowsItemsOfCurrentRoom()
    {
        Game game = new Game();
        game.processCommand(new Command("go", "east"));

        assertNotNull(game.getCurrentRoom().getItem("book"));
        String text = captureOutput(game, new Command("look", null));

        assertTrue(text.contains("in a lecture theater"));
        assertTrue(text.contains("book"), "应展示当前房间的 book 物件");
    }

    @Test
    void labRoomContainsMultipleItems()
    {
        Game game = new Game();
        game.processCommand(new Command("go", "south"));

        assertEquals(2, game.getCurrentRoom().getItems().size(), "实验室应存放两个物件");
    }

    @Test
    void lookWithExtraWordPrintsHint()
    {
        Game game = new Game();
        String text = captureOutput(game, new Command("look", "around"));

        assertTrue(text.contains("Look what?"), "多余参数时应给出提示");
    }
}
