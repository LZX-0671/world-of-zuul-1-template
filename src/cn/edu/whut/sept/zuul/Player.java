package cn.edu.whut.sept.zuul;

import java.util.Collection;
import java.util.LinkedHashMap;

/**
 * 表示玩家，保存玩家姓名、随身背包以及可携带的重量上限。
 * 背包中的物件按名称索引并保持放入顺序，便于稳定展示。
 */
public class Player
{
    private final String name;
    /** 玩家背包中的物件，键为物件名称。 */
    private final LinkedHashMap<String, Item> items;
    /** 玩家可携带的总重量上限。 */
    private final int maxWeight;

    /**
     * 创建玩家.
     * @param name 玩家姓名
     * @param maxWeight 可携带的重量上限，必须为非负数
     * @throws IllegalArgumentException 当重量上限为负数时抛出
     */
    public Player(String name, int maxWeight)
    {
        if (maxWeight < 0) {
            throw new IllegalArgumentException("负重上限不能为负数: " + maxWeight);
        }
        this.name = name;
        this.maxWeight = maxWeight;
        this.items = new LinkedHashMap<>();
    }

    /**
     * 返回玩家姓名.
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回玩家可携带的重量上限.
     * @return 重量上限
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 返回背包中的所有物件.
     * @return 物件集合
     */
    public Collection<Item> getItems()
    {
        return items.values();
    }

    /**
     * 按名称查找背包中的物件.
     * @param itemName 物件名称
     * @return 找到的物件；若背包中没有该物件则返回null
     */
    public Item getItem(String itemName)
    {
        return items.get(itemName);
    }

    /**
     * 计算背包内所有物件的重量总和.
     * @return 当前负重
     */
    public int getTotalWeight()
    {
        int total = 0;
        for (Item item : items.values()) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断加入该物件后是否仍不超过负重上限.
     * @param item 待判断的物件
     * @return 可以携带则返回true，否则返回false
     */
    public boolean canCarry(Item item)
    {
        return getTotalWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 尝试把物件放入背包，超过负重上限时拒绝放入.
     * @param item 要放入的物件
     * @return 成功放入返回true；超过负重上限返回false且背包不变
     */
    public boolean addItem(Item item)
    {
        if (!canCarry(item)) {
            return false;
        }
        items.put(item.getName(), item);
        return true;
    }

    /**
     * 从背包中移除指定名称的物件.
     * @param itemName 物件名称
     * @return 被移除的物件；若不存在则返回null
     */
    public Item removeItem(String itemName)
    {
        return items.remove(itemName);
    }

    /**
     * 返回背包中物件的清单文本.
     * @return 物件清单；若背包为空则给出相应提示
     */
    public String getItemString()
    {
        if (items.isEmpty()) {
            return "Items: nothing here";
        }
        StringBuilder result = new StringBuilder("Items:");
        for (Item item : items.values()) {
            result.append("\n  ").append(item.getLongDescription());
        }
        return result.toString();
    }
}
