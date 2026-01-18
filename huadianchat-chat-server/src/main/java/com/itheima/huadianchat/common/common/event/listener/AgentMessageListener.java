package com.itheima.huadianchat.common.common.event.listener;

import com.itheima.huadianchat.common.chat.dao.GroupMemberDao;
import com.itheima.huadianchat.common.chat.dao.RoomGroupDao;
import com.itheima.huadianchat.common.chat.domain.entity.Message;
import com.itheima.huadianchat.common.chat.domain.entity.RoomGroup;
import com.itheima.huadianchat.common.chat.domain.enums.MessageTypeEnum;
import com.itheima.huadianchat.common.chat.domain.vo.request.ChatMessageReq;
import com.itheima.huadianchat.common.chat.domain.vo.request.msg.TextMsgReq;
import com.itheima.huadianchat.common.chat.service.ChatService;
import com.itheima.huadianchat.common.common.event.AgentMessageEvent;
import com.itheima.huadianchat.common.common.event.GroupMemberAddEvent;
import com.itheima.huadianchat.common.openai.assistant.Assistant;
import com.itheima.huadianchat.common.openai.dao.AgentGroupDao;
import com.itheima.huadianchat.common.openai.holder.RequestContextHolder;
import com.itheima.huadianchat.common.openai.service.AgentService;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * ClassName: AgentMessageListener
 * Package: com.itheima.huadianchat.common.common.event.listener
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/12 15:43
 * @Version 1.0
 */
@Slf4j
@Component
public class AgentMessageListener {
    @Autowired
    private AgentService agentService;

    @Autowired
    private Assistant assistant;

    @Autowired
    private ChatService chatService;

    @Autowired
    private AgentGroupDao agentGroupDao;
    @Autowired
    private RoomGroupDao roomGroupDao;

    @Autowired
    private GroupMemberDao groupMemberDao;


    @Async
    @TransactionalEventListener(classes = AgentMessageEvent.class, fallbackExecution = true)
    public void sendAgentMsg(AgentMessageEvent event){
        log.info("开始生成智能回答");

        Message msg = event.getMsg();
        TextMsgReq body = event.getBody();
        //根据room_id获取群组id
        RoomGroup byRoomId = roomGroupDao.getByRoomId(msg.getRoomId());
        //获取这个群群主的id
        Long uid = groupMemberDao.getLord(byRoomId.getId());
        String agentText = agentGroupDao.getAgentText(msg.getRoomId(), uid);
        RequestContextHolder.setSystemMessage(agentText);
        String message = assistant.chat(body.getContent());
        ChatMessageReq request = new ChatMessageReq();

        request.setRoomId(msg.getRoomId());
        request.setMsgType(MessageTypeEnum.TEXT.getType());
        request.setBody(TextMsgReq.builder()
                .content(message)
                .build());
        Long msgId = chatService.sendMsg(request, 10001L);
        //返回完整消息格式，方便前端展示
        chatService.getMsgResp(msgId, 10001L);
    }
}
