package com.itheima.huadianchat.common.user.service;

import com.itheima.huadianchat.common.common.domain.response.CursorPageBaseResp;
import com.itheima.huadianchat.common.common.domain.response.PageBaseResp;
import com.itheima.huadianchat.common.common.domain.vo.request.CursorPageBaseReq;
import com.itheima.huadianchat.common.common.domain.vo.request.PageBaseReq;
import com.itheima.huadianchat.common.user.domain.vo.request.friend.FriendApplyReq;
import com.itheima.huadianchat.common.user.domain.vo.request.friend.FriendApproveReq;
import com.itheima.huadianchat.common.user.domain.vo.request.friend.FriendCheckReq;
import com.itheima.huadianchat.common.user.domain.vo.response.friend.FriendApplyResp;
import com.itheima.huadianchat.common.user.domain.vo.response.friend.FriendCheckResp;
import com.itheima.huadianchat.common.user.domain.vo.response.friend.FriendResp;
import com.itheima.huadianchat.common.user.domain.vo.response.friend.FriendUnreadResp;

/**
 * ClassName: FriendService
 * Package: com.itheima.huadianchat.common.user.service
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/3 22:30
 * @Version 1.0
 */
public interface FriendService {
    /**
     * 检查
     * 检查是否是自己好友
     *
     * @param request 请求
     * @param uid     uid
     * @return {@link FriendCheckResp}
     */
    FriendCheckResp check(Long uid, FriendCheckReq request);

    /**
     * 应用
     * 申请好友
     *
     * @param request 请求
     * @param uid     uid
     */
    void apply(Long uid, FriendApplyReq request);

    /**
     * 分页查询好友申请
     *
     * @param request 请求
     * @return {@link PageBaseResp}<{@link FriendApplyResp}>
     */
    PageBaseResp<FriendApplyResp> pageApplyFriend(Long uid, PageBaseReq request);

    /**
     * 申请未读数
     *
     * @return {@link FriendUnreadResp}
     */
    FriendUnreadResp unread(Long uid);

    /**
     * 同意好友申请
     *
     * @param uid     uid
     * @param request 请求
     */
    void applyApprove(Long uid, FriendApproveReq request);

    /**
     * 删除好友
     *
     * @param uid       uid
     * @param friendUid 朋友uid
     */
    void deleteFriend(Long uid, Long friendUid);

    CursorPageBaseResp<FriendResp> friendList(Long uid, CursorPageBaseReq request);
}
