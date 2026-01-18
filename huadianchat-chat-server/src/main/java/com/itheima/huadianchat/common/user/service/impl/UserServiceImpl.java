package com.itheima.huadianchat.common.user.service.impl;


import cn.hutool.core.util.StrUtil;
import com.itheima.huadianchat.common.common.event.UserBlackEvent;
import com.itheima.huadianchat.common.common.event.UserRegisterEvent;
import com.itheima.huadianchat.common.common.utils.AssertUtil;
import com.itheima.huadianchat.common.user.dao.BlackDao;
import com.itheima.huadianchat.common.user.dao.UserBackpackDao;
import com.itheima.huadianchat.common.user.dao.UserDao;
import com.itheima.huadianchat.common.user.domain.dto.ItemInfoDTO;
import com.itheima.huadianchat.common.user.domain.dto.SummeryInfoDTO;
import com.itheima.huadianchat.common.user.domain.entity.Black;
import com.itheima.huadianchat.common.user.domain.entity.User;
import com.itheima.huadianchat.common.user.domain.entity.UserBackpack;
import com.itheima.huadianchat.common.user.domain.enums.BlackTypeEnum;
import com.itheima.huadianchat.common.user.domain.enums.ItemEnum;
import com.itheima.huadianchat.common.user.domain.vo.request.user.*;
import com.itheima.huadianchat.common.user.domain.vo.response.user.BadgeResp;
import com.itheima.huadianchat.common.user.domain.vo.response.user.UserInfoResp;
import com.itheima.huadianchat.common.user.mapper.UserMapper;
import com.itheima.huadianchat.common.user.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.huadianchat.common.user.service.adapter.UserAdapter;
import com.itheima.huadianchat.common.user.service.cache.UserCache;
import com.itheima.huadianchat.common.user.service.cache.UserSummaryCache;
import io.swagger.models.auth.In;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author 魏贺
 * @since 2025-02-13
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserDao userDao;
    @Autowired
    private UserBackpackDao userBackpackDao;
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private BlackDao blackDao;
    @Autowired
    private UserSummaryCache userSummaryCache;

    @Autowired
    private UserCache userCache;

    @Override
    public void register(User user) {
//        boolean save = userDao.save(user);
//        return user.getId();
        userDao.save(user);
        applicationEventPublisher.publishEvent(new UserRegisterEvent(this, user));

        //todo 用户注册
    }
    @Override
    public UserInfoResp getUserInfo(Long uid) {
        User userInfo = userDao.getById(uid);
        Integer countByValidItemId = userBackpackDao.getCountByValidItemId(uid, ItemEnum.MODIFY_NAME_CARD.getId());
        return UserAdapter.buildUserInfoResp(userInfo, countByValidItemId);

    }

    @Override
    public void modifyName(Long uid, ModifyNameReq req) {
        //判断名字是不是重复
        String newName = req.getName();
//      AssertUtil.isFalse(sensitiveWordBs.hasSensitiveWord(newName), "名字中包含敏感词，请重新输入"); // 判断名字中有没有敏感词
        User oldUser = userDao.getByName(newName);
        AssertUtil.isEmpty(oldUser, "名字已经被抢占了，请换一个哦~~");
        //判断改名卡够不够
        UserBackpack firstValidItem = userBackpackDao.getFirstValidItem(uid, ItemEnum.MODIFY_NAME_CARD.getId());
        AssertUtil.isNotEmpty(firstValidItem, "改名次数不够了，等后续活动送改名卡哦");
        //使用改名卡
        boolean useSuccess = userBackpackDao.invalidItem(firstValidItem.getId());
        if (useSuccess) {//用乐观锁，就不用分布式锁了
            //改名
            userDao.modifyName(uid, req.getName());
//            //删除缓存
//            userCache.userInfoChange(uid);
        }
    }

    /**
     * 拉黑
     * @param req
     */
    @Override
    public void black(BlackReq req) {
        //先增加到黑名单
        Long uid = req.getUid();
        Black user = new Black();
        user.setTarget(uid.toString());
        user.setType(BlackTypeEnum.UID.getType());
        blackDao.save(user);
        User byId = userDao.getById(uid);
        blackIp(byId.getIpInfo().getCreateIp());
        blackIp(byId.getIpInfo().getUpdateIp());
        applicationEventPublisher.publishEvent(new UserBlackEvent(this,byId));
    }



    public void blackIp(String ip) {
        if (StrUtil.isBlank(ip)) {
            return;
        }
        try {
            Black user = new Black();
            user.setTarget(ip);
            user.setType(BlackTypeEnum.IP.getType());
            blackDao.save(user);
        } catch (Exception e) {
            log.error("duplicate black ip:{}"+ip);
        }
    }

    @Override
    public List<BadgeResp> badges(Long uid) {
        return null;
    }

    @Override
    public void wearingBadge(Long uid, WearingBadgeReq req) {

    }

    @Override
    public List<SummeryInfoDTO> getSummeryUserInfo(SummeryInfoReq req) {
        //需要前端同步的uid
        List<Long> uidList = getNeedSyncUidList(req.getReqList());
        //加载用户信息
        Map<Long, SummeryInfoDTO> batch = userSummaryCache.getBatch(uidList);
        return req.getReqList()
                .stream()
                .map(a -> batch.containsKey(a.getUid()) ? batch.get(a.getUid()) : SummeryInfoDTO.skip(a.getUid()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    private List<Long> getNeedSyncUidList(List<SummeryInfoReq.infoReq> reqList) {
        List<Long> needSyncUidList = new ArrayList<>();
        List<Long> collect = reqList.stream().map(SummeryInfoReq.infoReq::getUid).collect(Collectors.toList());
        List<Long> userModifyTime = userCache.getUserModifyTime(collect);
        for (int i = 0; i < reqList.size(); i++) {
            SummeryInfoReq.infoReq infoReq = reqList.get(i);
            Long modifyTime = userModifyTime.get(i);
            if (Objects.isNull(infoReq.getLastModifyTime()) || (Objects.nonNull(modifyTime) && modifyTime > infoReq.getLastModifyTime())) {
                needSyncUidList.add(infoReq.getUid());
            }
        }
        return needSyncUidList;
    }

    @Override
    public List<ItemInfoDTO> getItemInfo(ItemInfoReq req) {
        return null;
    }

}
