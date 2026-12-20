package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Player 类的单元测试，验证背包管理与负重上限约束。
 */
class PlayerTest
{
    @Test
    void newPlayerHasEmptyBackpackAndZeroWeight()
    {
        Player player = new Player("Adventurer", 10);

        assertEquals("Adventurer", player.getName());
        assertEquals(0, player.getItems().size());
        assertEquals(0, player.getTotalWeight());
        assertEquals(10, player.getMaxWeight());
    }

    @Test
    void addItemWithinLimitSucceedsAndUpdatesTotalWeight()
    {
        Player player = new Player("Adventurer", 10);
        Item lamp = new Item("lamp", "a brass lamp", 3);

        assertTrue(player.addItem(lamp));
        assertSame(lamp, player.getItem("lamp"));
        assertEquals(3, player.getTotalWeight());
    }

    @Test
    void addItemBeyondLimitFailsAndLeavesBackpackUnchanged()
    {
        Player player = new Player("Adventurer", 5);
        Item heavy = new Item("laptop", "a heavy laptop", 6);

        assertFalse(player.addItem(heavy));
        assertNull(player.getItem("laptop"));
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    void weightExactlyAtLimitIsAllowed()
    {
        Player player = new Player("Adventurer", 5);
        Item item = new Item("box", "a box", 5);

        assertTrue(player.addItem(item));
        assertEquals(5, player.getTotalWeight());
    }

    @Test
    void cumulativeWeightBeyondLimitIsRejected()
    {
        Player player = new Player("Adventurer", 5);
        player.addItem(new Item("lamp", "a brass lamp", 3));

        assertFalse(player.canCarry(new Item("book", "a thick book", 4)));
        assertFalse(player.addItem(new Item("book", "a thick book", 4)));
        assertEquals(3, player.getTotalWeight());
        assertEquals(1, player.getItems().size());
    }

    @Test
    void removeItemReducesTotalWeight()
    {
        Player player = new Player("Adventurer", 10);
        Item lamp = new Item("lamp", "a brass lamp", 3);
        player.addItem(lamp);

        assertSame(lamp, player.removeItem("lamp"));
        assertNull(player.getItem("lamp"));
        assertEquals(0, player.getTotalWeight());
    }

    @Test
    void itemStringListsCarriedItems()
    {
        Player player = new Player("Adventurer", 10);
        player.addItem(new Item("lamp", "a brass lamp", 3));

        assertTrue(player.getItemString().contains("lamp"));
    }

    @Test
    void negativeMaxWeightIsRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> new Player("Adventurer", -1));
    }
}
