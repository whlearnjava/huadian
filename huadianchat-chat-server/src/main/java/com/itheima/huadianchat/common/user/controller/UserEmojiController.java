package com.itheima.huadianchat.common.user.controller;


import com.itheima.huadianchat.common.common.domain.response.ApiResult;
import com.itheima.huadianchat.common.common.domain.response.IdRespVO;
import com.itheima.huadianchat.common.common.domain.vo.request.IdReqVO;
import com.itheima.huadianchat.common.common.intecepter.RequestHolder;
import com.itheima.huadianchat.common.user.domain.vo.request.user.UserEmojiReq;
import com.itheima.huadianchat.common.user.domain.vo.response.user.UserEmojiResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 用户表情包
 *
 * @author: WuShiJie
 * @createTime: 2023/7/3 14:21
 */
@RestController
@RequestMapping("/capi/user/emoji")
@Api(tags = "用户表情包管理相关接口")
public class UserEmojiController {




    /**
     * 表情包列表
     *
     * @return 表情包列表
     **/
    @GetMapping("/list")
    @ApiOperation("表情包列表")
    public ApiResult<List<UserEmojiResp>> getEmojisPage() {
        return ApiResult.success();
    }



}
