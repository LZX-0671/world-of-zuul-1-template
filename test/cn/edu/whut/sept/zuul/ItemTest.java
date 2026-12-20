package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Item 类的单元测试，验证名称、描述、重量及其合法性与展示格式。
 */
class ItemTest
{
    @Test
    void itemStoresNameDescriptionAndWeight()
    {
        Item item = new Item("lamp", "a brass lamp", 3);

        assertEquals("lamp", item.getName());
        assertEquals("a brass lamp", item.getDescription());
        assertEquals(3, item.getWeight());
    }

    @Test
    void longDescriptionContainsNameWeightAndDescription()
    {
        Item item = new Item("lamp", "a brass lamp", 3);
        String text = item.getLongDescription();

        assertTrue(text.contains("lamp"));
        assertTrue(text.contains("3"));
        assertTrue(text.contains("a brass lamp"));
    }

    @Test
    void negativeWeightIsRejected()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new Item("broken", "invalid weight", -1));
    }

    @Test
    void zeroWeightIsAllowed()
    {
        assertEquals(0, new Item("feather", "a light feather", 0).getWeight());
    }
}
