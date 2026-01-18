package com.itheima.huadianchat.common.openai.assistant;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.spring.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.request.RequestContextHolder;

import static dev.langchain4j.service.spring.AiServiceWiringMode.*;


/**
 * ClassName: Assistant
 * Package: com.itheima.huadianchat.common.openai.assistant
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/10 17:46
 * @Version 1.0
 */
@AiService(wiringMode = EXPLICIT, chatModel = "qwenChatModel",chatMemory = "chatMemory")
public interface Assistant {


    String chat(String userMessage);

}
