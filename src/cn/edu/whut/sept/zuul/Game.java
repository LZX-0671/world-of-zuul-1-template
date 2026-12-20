/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.Collection;
import java.util.Stack;

public class Game
{
    private Parser parser;
    private Room currentRoom;
    /** 玩家对象，保存背包与负重上限。 */
    private Player player;
    /** 玩家走过的房间历史：栈顶始终是进入当前房间之前所在的房间。 */
    private Stack<Room> roomHistory;

    /**
     * 创建游戏并初始化内部数据、玩家、房间历史栈和解析器.
     */
    public Game()
    {
        roomHistory = new Stack<>();
        player = new Player("Adventurer", 10);
        createRooms();
        parser = new Parser();
    }

    /**
     * 返回玩家当前所在的房间.
     * @return 当前房间对象
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 返回已记录的房间历史数量，用于测试与调试.
     * @return 历史栈中保存的房间数量
     */
    int getRoomHistorySize()
    {
        return roomHistory.size();
    }

    /**
     * 返回玩家对象，用于测试与调试.
     * @return 当前玩家对象
     */
    Player getPlayer()
    {
        return player;
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 为各房间放置初始物品，演示房间可存放任意数量的物件
        outside.addItem(new Item("lamp", "a brass lamp", 3));
        theater.addItem(new Item("book", "a thick textbook", 4));
        pub.addItem(new Item("beer", "a glass of beer", 1));
        lab.addItem(new Item("laptop", "a heavy laptop", 6));
        lab.addItem(new Item("coffee", "a cup of coffee", 1));
        office.addItem(new Item("key", "a small brass key", 1));

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        currentRoom = outside;  // start game outside
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     * 此处放宽为包可见，便于同包下的单元测试直接构造Command对象进行验证.
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    boolean processCommand(Command command)
    {
        boolean wantToQuit = false;

        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        }
        else if (commandWord.equals("go")) {
            goRoom(command);
        }
        else if (commandWord.equals("back")) {
            goBack(command);
        }
        else if (commandWord.equals("look")) {
            look(command);
        }
        else if (commandWord.equals("take")) {
            takeItem(command);
        }
        else if (commandWord.equals("drop")) {
            dropItem(command);
        }
        else if (commandWord.equals("items")) {
            showItems(command);
        }
        else if (commandWord.equals("quit")) {
            wantToQuit = quit(command);
        }
        // else command not recognised.
        return wantToQuit;
    }

    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行go指令，向房间的指定方向出口移动，如果该出口连接了另一个房间，则会进入该房间，
     * 否则打印输出错误提示信息.
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            // 成功移动前先把当前房间压入历史栈，供 back 命令回退使用。
            roomHistory.push(currentRoom);
            currentRoom = nextRoom;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行look指令，打印当前房间的描述、出口以及房间内放置的所有物件.
     * @param command 待处理的look指令
     */
    private void look(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Look what?");
            return;
        }
        System.out.println(currentRoom.getFullDescription());
    }

    /**
     * 执行take指令，把当前房间中的指定物件放入玩家背包.
     * 若物件不存在或放入后超过负重上限，则打印提示且保持房间与背包不变.
     * @param command 待处理的take指令
     */
    private void takeItem(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }

        String itemName = command.getSecondWord();
        Item item = currentRoom.getItem(itemName);
        if(item == null) {
            System.out.println("There is no " + itemName + " here.");
            return;
        }

        if(!player.addItem(item)) {
            System.out.println("You can't carry that much! Current weight: "
                    + player.getTotalWeight() + ", item weight: " + item.getWeight()
                    + ", limit: " + player.getMaxWeight() + ".");
            return;
        }

        currentRoom.removeItem(itemName);
        System.out.println("You took the " + itemName + ".");
    }

    /**
     * 执行drop指令，把玩家背包中的指定物件放回当前房间.
     * @param command 待处理的drop指令
     */
    private void dropItem(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }

        String itemName = command.getSecondWord();
        Item item = player.removeItem(itemName);
        if(item == null) {
            System.out.println("You don't have a " + itemName + ".");
            return;
        }

        currentRoom.addItem(item);
        System.out.println("You dropped the " + itemName + ".");
    }

    /**
     * 执行items指令，分别列出当前房间与玩家背包中的物件，
     * 并给出两者的总重量以及玩家的负重上限.
     * @param command 待处理的items指令
     */
    private void showItems(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Items what?");
            return;
        }

        System.out.println("Items in this room:");
        printItemLines(currentRoom.getItems());
        System.out.println("Room total weight: " + currentRoom.getTotalItemWeight());

        System.out.println();
        System.out.println("Your backpack:");
        printItemLines(player.getItems());
        System.out.println("Backpack total weight: " + player.getTotalWeight()
                + " / " + player.getMaxWeight());
    }

    /**
     * 逐行打印物件清单，清单为空时给出提示.
     * @param items 待打印的物件集合
     */
    private void printItemLines(Collection<Item> items)
    {
        if(items.isEmpty()) {
            System.out.println("  nothing here");
            return;
        }
        for(Item item : items) {
            System.out.println("  " + item.getLongDescription());
        }
    }

    /**
     * 执行back指令，把玩家带回上一个房间.
     * 若历史栈为空（玩家位于游戏起点），则打印提示并保持当前房间不变.
     * @param command 待处理的back指令
     */
    private void goBack(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Back what?");
            return;
        }

        if(roomHistory.isEmpty()) {
            System.out.println("You can't go back any further!");
            return;
        }

        currentRoom = roomHistory.pop();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     * @return 如果游戏需要退出则返回true，否则返回false.
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}