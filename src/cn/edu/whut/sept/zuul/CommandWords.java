package cn.edu.whut.sept.zuul;

/**
 * 保存游戏中所有合法命令字，并提供命令校验与帮助列表输出功能。
 */
public class CommandWords
{
    /** 游戏当前支持的全部命令字。新增命令时需在此处注册。 */
    private static final String[] validCommands = {
            "go", "quit", "help", "back", "look", "take", "drop", "items"
    };

    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定字符串是否为合法命令字.
     * @param aString 待校验的字符串
     * @return 若是合法命令字则返回true，否则返回false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 在终端打印全部合法命令字，供help指令使用.
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
