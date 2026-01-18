package com.itheima.huadianchat.common.openai.proxy;

import com.itheima.huadianchat.common.openai.dao.AgentGroupDao;
import com.itheima.huadianchat.common.openai.holder.RequestContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * ClassName: AssistantAspect
 * Package: com.itheima.huadianchat.common.openai.proxy
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/12 16:39
 * @Version 1.0
 */
@Aspect
@Component
@Slf4j
public class AssistantAspect {
    @Autowired
    private AgentGroupDao agentGroupDao;

    // 拦截 Assistant.chat() 方法
    @Around("execution(* com.itheima.huadianchat.common.openai.assistant.Assistant.chat(..)) && args(userMessage)")
    public Object injectSystemMessage(ProceedingJoinPoint joinPoint, String userMessage) throws Throwable {
        log.info("进入切面");
        String agentText = RequestContextHolder.getSystemMessage();
        log.info("提示词agentText:"+agentText);
        // 修改原始请求，将 agentText 拼接到用户输入前
        String modifiedInput = "[System: " + agentText + "] " + userMessage;

        // 调用原始方法
        return joinPoint.proceed(new Object[]{modifiedInput});
    }
}
