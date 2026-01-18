package com.itheima.huadianchat.common.chat.service;

import com.itheima.huadianchat.common.chat.domain.vo.request.ChatMessageMemberReq;
import com.itheima.huadianchat.common.chat.domain.vo.request.GroupAddReq;
import com.itheima.huadianchat.common.chat.domain.vo.request.member.MemberAddReq;
import com.itheima.huadianchat.common.chat.domain.vo.request.member.MemberDelReq;
import com.itheima.huadianchat.common.chat.domain.vo.request.member.MemberReq;
import com.itheima.huadianchat.common.chat.domain.vo.response.ChatMemberListResp;
import com.itheima.huadianchat.common.chat.domain.vo.response.ChatRoomResp;
import com.itheima.huadianchat.common.chat.domain.vo.response.MemberResp;
import com.itheima.huadianchat.common.common.domain.response.CursorPageBaseResp;
import com.itheima.huadianchat.common.common.domain.vo.request.CursorPageBaseReq;
import com.itheima.huadianchat.common.user.domain.vo.response.ws.ChatMemberResp;

import java.util.List;

/**
 * ClassName: RoomAppService
 * Package: com.itheima.huadianchat.common.chat.service
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/10 22:49
 * @Version 1.0
 */
public interface RoomAppService {
    /**
     * 获取会话列表--支持未登录态
     */
    CursorPageBaseResp<ChatRoomResp> getContactPage(CursorPageBaseReq request, Long uid);

    /**
     * 获取群组信息
     */
    MemberResp getGroupDetail(Long uid, long roomId);

    CursorPageBaseResp<ChatMemberResp> getMemberPage(MemberReq request);

    List<ChatMemberListResp> getMemberList(ChatMessageMemberReq request);

    void delMember(Long uid, MemberDelReq request);

    void addMember(Long uid, MemberAddReq request);

    Long addGroup(Long uid, GroupAddReq request);

    ChatRoomResp getContactDetail(Long uid, Long roomId);
//
    ChatRoomResp getContactDetailByFriend(Long uid, Long friendUid);
}
