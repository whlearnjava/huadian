package com.itheima.huadianchat.common.openai.config;

import com.itheima.huadianchat.common.openai.assistant.Assistant;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ClassName: QwenConfig
 * Package: com.itheima.huadianchat.common.common.config
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/10 17:40
 * @Version 1.0
 */
@Configuration
public class QwenConfig {
    @Bean
    public QwenChatModel qwenChatModel(
            @Value("${langchain4j.community.models.dashscope.chat-model.api-key}") String apiKey,
            @Value("${langchain4j.community.models.dashscope.chat-model.model-name}") String modelName
    ) {
        return QwenChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .build();
    }
    @Bean
    public Assistant assistant(QwenChatModel qwenChatModel) {
        return AiServices.create(Assistant.class, qwenChatModel);
    }
}
