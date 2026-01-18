package com.itheima.huadianchat.common.openai.holder;

/**
 * ClassName: AgentContextHolder
 * Package: com.itheima.huadianchat.common.openai.holder
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/12 16:27
 * @Version 1.0
 */
public class RequestContextHolder {
    private static final ThreadLocal<String> SYSTEM_PROMPT = new ThreadLocal<>();

    public static void setSystemMessage(String prompt) {
        SYSTEM_PROMPT.set(prompt);
    }

    public static String getSystemMessage() {
        return SYSTEM_PROMPT.get();
    }

    public static void clear() {
        SYSTEM_PROMPT.remove();
    }

}
