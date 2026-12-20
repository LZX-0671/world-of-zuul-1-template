package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Room 类的单元测试，验证房间可存放多个物件及其清单展示能力。
 */
class RoomTest
{
    @Test
    void newRoomHasNoItems()
    {
        Room room = new Room("a test room");

        assertEquals(0, room.getItems().size());
        assertTrue(room.getItemString().contains("nothing here"));
    }

    @Test
    void roomCanHoldMultipleItems()
    {
        Room room = new Room("a test room");
        Item lamp = new Item("lamp", "a brass lamp", 3);
        Item book = new Item("book", "a thick book", 5);

        room.addItem(lamp);
        room.addItem(book);

        assertEquals(2, room.getItems().size());
        assertSame(lamp, room.getItem("lamp"));
        assertSame(book, room.getItem("book"));
    }

    @Test
    void removeItemReturnsTheItemAndDeletesIt()
    {
        Room room = new Room("a test room");
        Item lamp = new Item("lamp", "a brass lamp", 3);
        room.addItem(lamp);

        assertSame(lamp, room.removeItem("lamp"));
        assertNull(room.getItem("lamp"));
        assertEquals(0, room.getItems().size());
    }

    @Test
    void removingMissingItemReturnsNull()
    {
        Room room = new Room("a test room");

        assertNull(room.removeItem("missing"));
    }

    @Test
    void itemStringListsAllItemNames()
    {
        Room room = new Room("a test room");
        room.addItem(new Item("lamp", "a brass lamp", 3));
        room.addItem(new Item("book", "a thick book", 5));

        String text = room.getItemString();

        assertTrue(text.contains("lamp"));
        assertTrue(text.contains("book"));
    }

    @Test
    void totalItemWeightSumsAllItems()
    {
        Room room = new Room("a test room");
        room.addItem(new Item("lamp", "a brass lamp", 3));
        room.addItem(new Item("book", "a thick book", 5));

        assertEquals(8, room.getTotalItemWeight());

        room.removeItem("book");
        assertEquals(3, room.getTotalItemWeight());
    }

    @Test
    void fullDescriptionIncludesRoomExitsAndItems()
    {
        Room room = new Room("a test room");
        room.setExit("north", new Room("another room"));
        room.addItem(new Item("lamp", "a brass lamp", 3));

        String text = room.getFullDescription();

        assertTrue(text.contains("a test room"));
        assertTrue(text.contains("Exits: north"));
        assertTrue(text.contains("lamp"));
    }
}
