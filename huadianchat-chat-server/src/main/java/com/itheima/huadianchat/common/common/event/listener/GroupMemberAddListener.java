package com.itheima.huadianchat.common.common.event.listener;

import com.itheima.huadianchat.common.chat.cache.GroupMemberCache;
import com.itheima.huadianchat.common.chat.cache.MsgCache;
import com.itheima.huadianchat.common.chat.dao.GroupMemberDao;
import com.itheima.huadianchat.common.chat.domain.entity.GroupMember;
import com.itheima.huadianchat.common.chat.domain.entity.RoomGroup;
import com.itheima.huadianchat.common.chat.domain.vo.request.ChatMessageReq;
import com.itheima.huadianchat.common.chat.service.ChatService;
import com.itheima.huadianchat.common.chat.service.adapter.MemberAdapter;
import com.itheima.huadianchat.common.chat.service.adapter.RoomAdapter;
import com.itheima.huadianchat.common.common.event.GroupMemberAddEvent;
import com.itheima.huadianchat.common.user.dao.UserDao;
import com.itheima.huadianchat.common.user.domain.entity.User;
import com.itheima.huadianchat.common.user.domain.enums.WSBaseResp;
import com.itheima.huadianchat.common.user.domain.vo.response.ws.WSMemberChange;
import com.itheima.huadianchat.common.user.service.WebSocketService;
import com.itheima.huadianchat.common.user.service.cache.UserInfoCache;
import com.itheima.huadianchat.common.user.service.impl.PushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ClassName: GroupMemberAddListener
 * Package: com.itheima.huadianchat.common.common.event.listener
 * Description:添加群成员监听器
 *
 * @Author 看到风
 * @Create 2025/8/7 9:07
 * @Version 1.0
 */
@Slf4j
@Component
public class GroupMemberAddListener {
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private ChatService chatService;
    @Autowired
    private MsgCache msgCache;
    @Autowired
    private UserInfoCache userInfoCache;
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;
    @Autowired
    private GroupMemberDao groupMemberDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private GroupMemberCache groupMemberCache;
    @Autowired
    private PushService pushService;



    //创建群聊时给每个群成员发送消息
    @Async
    @TransactionalEventListener(classes = GroupMemberAddEvent.class, fallbackExecution = true)
    public void sendAddMsg(GroupMemberAddEvent event) {
        log.info("发送系统消息");
        List<GroupMember> memberList = event.getMemberList();
        RoomGroup roomGroup = event.getRoomGroup();
        Long inviteUid = event.getInviteUid();
        User user = userInfoCache.get(inviteUid);
        List<Long> uidList = memberList.stream().map(GroupMember::getUid).collect(Collectors.toList());
        ChatMessageReq chatMessageReq = RoomAdapter.buildGroupAddMessage(roomGroup, user, userInfoCache.getBatch(uidList));
        log.info("chatMessageReq:"+chatMessageReq);
        //todo
//        chatService.sendMsg(chatMessageReq, User.UID_SYSTEM); 微微改，谁邀请到谁发
        chatService.sendMsg(chatMessageReq,inviteUid);
    }

    @Async
    @TransactionalEventListener(classes = GroupMemberAddEvent.class, fallbackExecution = true)
    public void sendChangePush(GroupMemberAddEvent event) {
        List<GroupMember> memberList = event.getMemberList();
        RoomGroup roomGroup = event.getRoomGroup();
        List<Long> memberUidList = groupMemberCache.getMemberUidList(roomGroup.getRoomId());
        List<Long> uidList = memberList.stream().map(GroupMember::getUid).collect(Collectors.toList());
        List<User> users = userDao.listByIds(uidList);
        users.forEach(user -> {
            WSBaseResp<WSMemberChange> ws = MemberAdapter.buildMemberAddWS(roomGroup.getRoomId(), user);
            pushService.sendPushMsg(ws, memberUidList);
        });
        //移除缓存
        groupMemberCache.evictMemberUidList(roomGroup.getRoomId());
    }

}
