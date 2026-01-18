package com.itheima.huadianchat.common.user.consumer;

import com.itheima.huadianchat.common.common.constant.MQConstant;
import com.itheima.huadianchat.common.common.domain.dto.dto.PushMessageDTO;
import com.itheima.huadianchat.common.user.domain.enums.WSPushTypeEnum;
import com.itheima.huadianchat.common.user.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.websocket.OnMessage;

/**
 * ClassName: PushConsumer
 * Package: com.itheima.huadianchat.common.user.consumer
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/21 14:25
 * @Version 1.0
 */
@RocketMQMessageListener(topic = MQConstant.PUSH_TOPIC, consumerGroup = MQConstant.PUSH_GROUP, messageModel = MessageModel.BROADCASTING)
@Component
@Slf4j
public class PushConsumer implements RocketMQListener<PushMessageDTO> {
    @Autowired
    private WebSocketService webSocketService;


    @Override
    public void onMessage(PushMessageDTO message) {
        WSPushTypeEnum wsPushTypeEnum = WSPushTypeEnum.of(message.getPushType());
        switch (wsPushTypeEnum){
            case USER :
                message.getUidList().forEach(uid->{
                    webSocketService.sendToUid(message.getWsBaseMsg(),uid);
                });
                break;
            case ALL:
                webSocketService.sendToAllOnline(message.getWsBaseMsg(),null);
                break;
        }
        log.info("消费成功");
    }
}
