package com.itheima.huadianchat.common.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.huadianchat.common.user.domain.dto.ItemInfoDTO;
import com.itheima.huadianchat.common.user.domain.dto.SummeryInfoDTO;
import com.itheima.huadianchat.common.user.domain.entity.User;
import com.itheima.huadianchat.common.user.domain.vo.request.user.*;
import com.itheima.huadianchat.common.user.domain.vo.response.user.BadgeResp;
import com.itheima.huadianchat.common.user.domain.vo.response.user.UserInfoResp;

import java.util.List;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author 魏贺
 * @since 2025-02-13
 */
public interface UserService extends IService<User> {
    //用户注册
    void register(User user);

    /*
    获取前端展示信息
     */
    UserInfoResp getUserInfo(Long uid);

    /*
       改名
     */
    void modifyName(Long uid, ModifyNameReq req);

    //拉黑
    void black(BlackReq req);

    /**
     * 用户徽章列表
     *
     * @param uid
     */
    List<BadgeResp> badges(Long uid);

    /**
     * 佩戴徽章
     *
     * @param uid
     * @param req
     */
    void wearingBadge(Long uid, WearingBadgeReq req);


    /**
     * 获取用户汇总信息
     *
     * @param req
     * @return
     */
    List<SummeryInfoDTO> getSummeryUserInfo(SummeryInfoReq req);

    List<ItemInfoDTO> getItemInfo(ItemInfoReq req);
}
