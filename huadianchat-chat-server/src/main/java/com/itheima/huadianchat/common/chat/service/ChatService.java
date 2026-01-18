package com.itheima.huadianchat.common.chat.service;



import com.itheima.huadianchat.common.chat.domain.dto.MsgReadInfoDTO;
import com.itheima.huadianchat.common.chat.domain.entity.Message;
import com.itheima.huadianchat.common.chat.domain.vo.request.*;
import com.itheima.huadianchat.common.chat.domain.vo.request.member.MemberReq;
import com.itheima.huadianchat.common.chat.domain.vo.response.ChatMemberStatisticResp;
import com.itheima.huadianchat.common.chat.domain.vo.response.ChatMessageReadResp;
import com.itheima.huadianchat.common.chat.domain.vo.response.ChatMessageResp;
import com.itheima.huadianchat.common.common.domain.response.CursorPageBaseResp;
import com.itheima.huadianchat.common.user.domain.vo.response.ws.ChatMemberResp;

import java.util.Collection;
import java.util.List;


/**
 * Description: 消息处理类
 */
public interface ChatService {

    /**
     * 发送消息
     */
    Long sendMsg(ChatMessageReq request, Long uid);

    /**
     * 根据消息获取消息前端展示的物料
     */
    ChatMessageResp getMsgResp(Message message, Long receiveUid);

    /**
     * 根据消息获取消息前端展示的物料
     */
    ChatMessageResp getMsgResp(Long msgId, Long receiveUid);

    /**
     * 获取群成员列表
     */
    CursorPageBaseResp<ChatMemberResp> getMemberPage(List<Long> memberUidList, MemberReq request);

    /**
     * 获取消息列表
     */
    CursorPageBaseResp<ChatMessageResp> getMsgPage(ChatMessagePageReq req,Long uid);

    void msgRead(Long uid, ChatMessageMemberReq request);


    Collection<MsgReadInfoDTO> getMsgReadInfo(Long uid, ChatMessageReadInfoReq request);

    CursorPageBaseResp<ChatMessageReadResp> getReadPage(Long uid, ChatMessageReadReq request);

    //获取人数
    ChatMemberStatisticResp getMemberStatistic();

    void setMsgMark(Long uid, ChatMessageMarkReq request);
}
