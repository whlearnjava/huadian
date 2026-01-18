package com.itheima.huadianchat.common.openai.config;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ClassName: MemoryChatAssistantConfig
 * Package: com.itheima.huadianchat.common.openai.config
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/12 14:43
 * @Version 1.0
 */
@Configuration
public class MemoryChatAssistantConfig {
    @Bean
    ChatMemory chatMemory() {
        //设置聊天记忆记录的message数量
        return MessageWindowChatMemory.withMaxMessages(10);
    }
}
