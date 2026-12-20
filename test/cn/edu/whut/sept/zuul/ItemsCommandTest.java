package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * items 命令的单元测试，验证房间物品、背包物品、各自总重量与负重上限的展示。
 */
class ItemsCommandTest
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
    void itemsIsARecognisedCommand()
    {
        assertTrue(new CommandWords().isCommand("items"), "items 应被识别为合法命令");
    }

    @Test
    void itemsShowsRoomItemsAndEmptyBackpackAtStart()
    {
        Game game = new Game();
        String text = captureOutput(game, new Command("items", null));

        assertTrue(text.contains("Items in this room:"));
        assertTrue(text.contains("lamp"), "应列出房间内的 lamp");
        assertTrue(text.contains("Room total weight: 3"), "应显示房间物品总重量");
        assertTrue(text.contains("Your backpack:"));
        assertTrue(text.contains("nothing here"), "空背包应给出提示");
        assertTrue(text.contains("Backpack total weight: 0 / 10"), "应显示背包重量与上限");
    }

    @Test
    void itemsReflectsBackpackAfterTakingItem()
    {
        Game game = new Game();
        game.processCommand(new Command("take", "lamp"));

        String text = captureOutput(game, new Command("items", null));

        assertTrue(text.contains("Room total weight: 0"), "取走后房间总重量应为0");
        assertTrue(text.contains("nothing here"), "房间清空后应给出提示");
        assertTrue(text.contains("lamp"), "背包中应列出 lamp");
        assertTrue(text.contains("Backpack total weight: 3 / 10"));
    }

    @Test
    void itemsShowsBothTotalsWhenRoomAndBackpackBothHaveItems()
    {
        Game game = new Game();
        game.processCommand(new Command("go", "south"));
        game.processCommand(new Command("take", "laptop"));

        String text = captureOutput(game, new Command("items", null));

        assertTrue(text.contains("coffee"), "房间中应剩 coffee");
        assertTrue(text.contains("Room total weight: 1"));
        assertTrue(text.contains("laptop"), "背包中应有 laptop");
        assertTrue(text.contains("Backpack total weight: 6 / 10"));
    }

    @Test
    void itemsWithExtraWordPrintsHint()
    {
        Game game = new Game();

        assertTrue(captureOutput(game, new Command("items", "please"))
                .contains("Items what?"));
    }
}
