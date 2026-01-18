package com.itheima.huadianchat.common.chat.service;

import com.itheima.huadianchat.common.chat.domain.vo.request.admin.AdminAddReq;
import com.itheima.huadianchat.common.chat.domain.vo.request.admin.AdminRevokeReq;
import com.itheima.huadianchat.common.chat.domain.vo.request.member.MemberExitReq;

/**
 * ClassName: IGroupMemberService
 * Package: com.itheima.huadianchat.common.chat.service
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/7 8:47
 * @Version 1.0
 */
public interface IGroupMemberService {
    /**
     * 增加管理员
     */
    void addAdmin(Long uid, AdminAddReq request);

    /**
     * 撤销管理员
     */
    void revokeAdmin(Long uid, AdminRevokeReq request);

    /**
     * 退出群聊
     */
    void exitGroup(Long uid, MemberExitReq request);
}
