package com.itheima.huadianchat.common.common.event;

import com.itheima.huadianchat.common.chat.domain.entity.Message;
import com.itheima.huadianchat.common.chat.domain.vo.request.msg.TextMsgReq;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * ClassName: AgentMessageEvent
 * Package: com.itheima.huadianchat.common.common.event
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/12 15:41
 * @Version 1.0
 */
@Getter
public class AgentMessageEvent extends ApplicationEvent {
    private final Message msg;
    private final TextMsgReq body;

    public AgentMessageEvent(Object source,Message msg,TextMsgReq body) {
        super(source);
        this.body = body;
        this.msg = msg;
    }
}
