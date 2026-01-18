package com.itheima.huadianchat.common.user.controller;

import com.itheima.huadianchat.common.common.domain.response.ApiResult;
import com.itheima.huadianchat.common.common.domain.response.CursorPageBaseResp;
import com.itheima.huadianchat.common.common.domain.response.PageBaseResp;
import com.itheima.huadianchat.common.common.domain.vo.request.CursorPageBaseReq;
import com.itheima.huadianchat.common.common.domain.vo.request.PageBaseReq;
import com.itheima.huadianchat.common.common.intecepter.RequestHolder;
import com.itheima.huadianchat.common.user.domain.vo.request.friend.FriendApplyReq;
import com.itheima.huadianchat.common.user.domain.vo.request.friend.FriendApproveReq;
import com.itheima.huadianchat.common.user.domain.vo.request.friend.FriendCheckReq;
import com.itheima.huadianchat.common.user.domain.vo.request.friend.FriendDeleteReq;
import com.itheima.huadianchat.common.user.domain.vo.response.friend.FriendApplyResp;
import com.itheima.huadianchat.common.user.domain.vo.response.friend.FriendCheckResp;
import com.itheima.huadianchat.common.user.domain.vo.response.friend.FriendResp;
import com.itheima.huadianchat.common.user.domain.vo.response.friend.FriendUnreadResp;
import com.itheima.huadianchat.common.user.service.FriendService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * ClassName: FriendController
 * Package: com.itheima.huadianchat.common.user.controller
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/3 22:29
 * @Version 1.0
 */
@RestController
@RequestMapping("/capi/user/friend")
@Api(tags = "好友相关接口")
@Slf4j
public class FriendController {
    @Resource
    private FriendService friendService;

    @GetMapping("/check")
    @ApiOperation("批量判断是否是自己好友")
    public ApiResult<FriendCheckResp> check(@Valid FriendCheckReq request) {
        Long uid = RequestHolder.get().getUid();
        return ApiResult.success(friendService.check(uid, request));
    }

    @PostMapping("/apply")
    @ApiOperation("申请好友")
    public ApiResult<Void> apply(@Valid @RequestBody FriendApplyReq request) {
        Long uid = RequestHolder.get().getUid();
        friendService.apply(uid, request);
        return ApiResult.success();
    }

    @DeleteMapping()
    @ApiOperation("删除好友")
    public ApiResult<Void> delete(@Valid @RequestBody FriendDeleteReq request) {
        Long uid = RequestHolder.get().getUid();
        friendService.deleteFriend(uid, request.getTargetUid());
        return ApiResult.success();
    }

    @GetMapping("/apply/page")
    @ApiOperation("好友申请列表")
    public ApiResult<PageBaseResp<FriendApplyResp>> page(@Valid PageBaseReq request) {
        Long uid = RequestHolder.get().getUid();
        return ApiResult.success(friendService.pageApplyFriend(uid, request));
    }

    @GetMapping("/apply/unread")
    @ApiOperation("申请未读数")
    public ApiResult<FriendUnreadResp> unread() {
        Long uid = RequestHolder.get().getUid();
        return ApiResult.success(friendService.unread(uid));
    }

    @PutMapping("/apply")
    @ApiOperation("审批同意")
    public ApiResult<Void> applyApprove(@Valid @RequestBody FriendApproveReq request) {
        friendService.applyApprove(RequestHolder.get().getUid(), request);
        return ApiResult.success();
    }

    @GetMapping("/page")
    @ApiOperation("联系人列表")
    public ApiResult<CursorPageBaseResp<FriendResp>> friendList(@Valid CursorPageBaseReq request) {
        Long uid = RequestHolder.get().getUid();
        return ApiResult.success(friendService.friendList(uid, request));
    }
}


