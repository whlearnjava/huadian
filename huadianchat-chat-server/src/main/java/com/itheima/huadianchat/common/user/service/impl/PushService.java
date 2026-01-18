package com.itheima.huadianchat.common.user.service.impl;

import com.itheima.huadian.transaction.service.MQProducer;
import com.itheima.huadianchat.common.common.constant.MQConstant;
import com.itheima.huadianchat.common.common.domain.dto.dto.PushMessageDTO;
import com.itheima.huadianchat.common.user.domain.enums.WSBaseResp;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ClassName: PushService
 * Package: com.itheima.huadianchat.common.user.service
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/19 22:52
 * @Version 1.0
 */
@Service
@Slf4j
public class PushService {
    @Autowired
    private MQProducer mqProducer;

    public void sendPushMsg(WSBaseResp<?> msg, List<Long> uidList) {
        mqProducer.sendMsg(MQConstant.PUSH_TOPIC, new PushMessageDTO(uidList, msg));
    }

    public void sendPushMsg(WSBaseResp<?> msg, Long uid) {
        mqProducer.sendMsg(MQConstant.PUSH_TOPIC, new PushMessageDTO(uid, msg));
    }

    public void sendPushMsg(WSBaseResp<?> msg) {
        mqProducer.sendMsg(MQConstant.PUSH_TOPIC, new PushMessageDTO(msg));
    }

}
