package cn.edu.whut.sept.zuul;

/**
 * 表示游戏中可放置于房间、可被玩家拾取的物件.
 * 每个物件包含名称、描述和重量，其中重量用于后续计算玩家的负重总量。
 */
public class Item
{
    private final String name;
    private final String description;
    private final int weight;

    /**
     * 创建一个物件.
     * @param name 物件名称，作为命令中指定物件的标识
     * @param description 物件的文字描述
     * @param weight 物件重量，必须为非负数
     * @throws IllegalArgumentException 当重量为负数时抛出
     */
    public Item(String name, String description, int weight)
    {
        if (weight < 0) {
            throw new IllegalArgumentException("物品重量不能为负数: " + weight);
        }
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 返回物件名称.
     * @return 物件名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回物件描述.
     * @return 物件描述文本
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 返回物件重量.
     * @return 物件重量（非负整数）
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 返回物件的完整描述，供房间清单等界面展示.
     * @return 包含名称、重量和描述的单行文本
     */
    public String getLongDescription()
    {
        return name + " (weight: " + weight + ") - " + description;
    }
}
