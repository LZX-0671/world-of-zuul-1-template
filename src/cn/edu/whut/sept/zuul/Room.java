package cn.edu.whut.sept.zuul;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Set;

/**
 * 表示迷宫中的一个房间，保存房间描述、通向其他房间的出口以及房间内放置的物件。
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;
    /** 房间内的物件，按名称索引并保持放入顺序，以保证展示结果稳定。 */
    private LinkedHashMap<String, Item> items;

    /**
     * 创建一个房间.
     * @param description 房间的文字描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new LinkedHashMap<>();
    }

    /**
     * 设置房间在某个方向上的出口.
     * @param direction 出口方向
     * @param neighbor 该方向连接的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回房间的简短描述.
     * @return 房间描述文本
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回房间的描述与出口信息.
     * @return 房间描述及出口列表
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 返回房间的完整描述，包括房间说明、出口以及房间内的物件清单.
     * @return 可供 look 命令直接展示的完整文本
     */
    public String getFullDescription()
    {
        return getLongDescription() + "\n" + getItemString();
    }

    /**
     * 把一个物件放入当前房间.
     * @param item 要放入的物件
     */
    public void addItem(Item item)
    {
        items.put(item.getName(), item);
    }

    /**
     * 按名称查找房间内的物件.
     * @param name 物件名称
     * @return 找到的物件；若房间内没有该物件则返回null
     */
    public Item getItem(String name)
    {
        return items.get(name);
    }

    /**
     * 从房间中移除指定名称的物件.
     * @param name 物件名称
     * @return 被移除的物件；若不存在则返回null
     */
    public Item removeItem(String name)
    {
        return items.remove(name);
    }

    /**
     * 返回房间内放置的所有物件.
     * @return 物件集合
     */
    public Collection<Item> getItems()
    {
        return items.values();
    }

    /**
     * 计算房间内所有物件的重量总和.
     * @return 房间内物件总重量
     */
    public int getTotalItemWeight()
    {
        int total = 0;
        for (Item item : items.values()) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 返回房间内物件的清单文本.
     * @return 物件清单；若房间为空则给出相应提示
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

    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 返回指定方向上的相邻房间.
     * @param direction 出口方向
     * @return 相邻房间；若该方向没有出口则返回null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}


