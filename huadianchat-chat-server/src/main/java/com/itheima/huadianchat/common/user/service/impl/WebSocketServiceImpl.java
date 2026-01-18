package com.itheima.huadianchat.common.user.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import com.itheima.huadianchat.common.common.event.UserOfflineEvent;
import com.itheima.huadianchat.common.common.event.UserOnlineEvent;
import com.itheima.huadianchat.common.threadpool.config.ThreadPoolConfig;
import com.itheima.huadianchat.common.user.dao.UserDao;
import com.itheima.huadianchat.common.user.domain.dto.WSChannelExtraDTO;
import com.itheima.huadianchat.common.user.domain.entity.User;
import com.itheima.huadianchat.common.user.domain.enums.RoleEnum;
import com.itheima.huadianchat.common.user.domain.enums.WSBaseResp;
import com.itheima.huadianchat.common.user.service.IRoleService;
import com.itheima.huadianchat.common.user.service.LoginService;
import com.itheima.huadianchat.common.user.service.NettyUtil;
import com.itheima.huadianchat.common.user.service.WebSocketService;
import com.itheima.huadianchat.common.user.service.adapter.WSAdapter;
import com.itheima.huadianchat.common.user.service.cache.UserCache;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.result.WxMpQrCodeTicket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

/**
 * ClassName: WebSocketServiceImpl
 * Package: com.itheima.huadianchat.common.user.service.impl
 * Description:
 * 专门管理websocket的逻辑，包括推拉
 * @Author 看到风
 * @Create 2025/2/14 11:08
 * @Version 1.0
 */
@Component
@Slf4j
public class WebSocketServiceImpl implements WebSocketService {
    @Autowired
    @Lazy
    private WxMpService wxMpService;
    @Autowired
    private UserDao userDao;
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;
    @Autowired
    private LoginService loginService;
    @Autowired
    @Qualifier(ThreadPoolConfig.WS_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private UserCache userCache;
    @Autowired
    private IRoleService iRoleService;


    /**
     * 所有已连接的websocket连接列表和一些额外参数 管理所有用户的连接（登录态/游客）
     */
    private static final ConcurrentHashMap<Channel, WSChannelExtraDTO> ONLINE_WS_MAP = new ConcurrentHashMap<>();
    /**
     * 所有在线的用户和对应的socket,一个用户可能有多个channel
     */
    private static final ConcurrentHashMap<Long, CopyOnWriteArrayList<Channel>> ONLINE_UID_MAP = new ConcurrentHashMap<>();


    private static final Duration EXPIRE_TIME = Duration.ofHours(1);
    private static final Long MAX_MUM_SIZE = 10000L;
    /**
     * 所有请求登录的code与channel关系 临时保存登录code和channel的映射关系
     */
    public static final Cache<Integer, Channel> WAIT_LOGIN_MAP = Caffeine.newBuilder()
            .expireAfterWrite(EXPIRE_TIME)
            .maximumSize(MAX_MUM_SIZE)
            .build();
    @Override
    public void connect(Channel channel) {
        ONLINE_WS_MAP.put(channel, new WSChannelExtraDTO());
    }

    /**
     * 处理用户登录请求，需要返回一张带code的二维码
     *
     * @param channel
     */
//    @SneakyThrows
    @Override
    public void handleLoginReq(Channel channel) {
        try {
            Integer code = generateLoginCode(channel);
            WxMpQrCodeTicket ticket = wxMpService.getQrcodeService().qrCodeCreateTmpTicket(code, (int) EXPIRE_TIME.getSeconds());
            sendMsg(channel, WSAdapter.buildLoginResp(ticket));
        } catch (WxErrorException e) {
            log.error("获取二维码失败，可能接口被封禁，错误信息：{}", e.getMessage());
        }
    }

    @Override
    public void removed(Channel channel) {
        WSChannelExtraDTO wsChannelExtraDTO = ONLINE_WS_MAP.get(channel);
        Optional<Long> uidOptional = Optional.ofNullable(wsChannelExtraDTO)
                .map(WSChannelExtraDTO::getUid);
        boolean offlineAll = offline(channel, uidOptional);
        if (uidOptional.isPresent() && offlineAll) {//已登录用户断连,并且全下线成功
            User user = new User();
            user.setId(uidOptional.get());
            user.setLastOptTime(new Date());
            applicationEventPublisher.publishEvent(new UserOfflineEvent(this, user));
        }
    }

    @Override
    public void scanLoginSuccess(Integer loginCode, Long id) {
        //确认链接在机器上
        Channel channel = WAIT_LOGIN_MAP.getIfPresent(loginCode);
        if(Objects.isNull(channel)){
            return;
        }
        User user = userDao.getById(id);
        //移除code
        WAIT_LOGIN_MAP.invalidate(loginCode);
        //调用登录模块获取token
        String token = loginService.login(id);
        //用户登录
        loginSuccess(channel,user,token);
    }

    @Override
    public void waitAuthorize(Integer loginCode) {
        Channel channel = WAIT_LOGIN_MAP.getIfPresent(loginCode);
        if(Objects.isNull(channel)){
            return;
        }
        sendMsg(channel,WSAdapter.buildWaitAuthorizeResp());
    }

    @Override
    public void authorize(Channel channel, String token) {
        //验证是否有效
        Long validUid = loginService.getValidUid(token);
        if(Objects.nonNull(validUid)) {
            User user = userDao.getById(validUid);
            //方法
            loginSuccess(channel,user,token);
        }else {
            sendMsg(channel,WSAdapter.buildInvalidTokenResp());
        }
    }

    @Override
    public void sendToAllOnline(WSBaseResp<?> wsBaseResp, Long skipUid) {
        ONLINE_WS_MAP.forEach((channel, ext) -> {
            if (Objects.nonNull(skipUid) && Objects.equals(ext.getUid(), skipUid)) {
                return;
            }
            threadPoolTaskExecutor.execute(() -> sendMsg(channel, wsBaseResp));
        });
    }



    private void loginSuccess(Channel channel, User user, String token) {
//        //保存channel的对应uid
//        WSChannelExtraDTO wsChannelExtraDTO = ONLINE_WS_MAP.get(channel);
//        wsChannelExtraDTO.setUid(user.getId());
//        //todo 用户上线成功事件
//        //推送消息
//        sendMsg(channel, WSAdapter.buildResp(user, token));
//        user.setLastOptTime(new Date());
//        System.out.println(NettyUtil.getAttr(channel,NettyUtil.IP));
////        user.getIpInfo().refreshIp(NettyUtil.getAttr(channel,NettyUtil.IP));
//        user.refreshIp(NettyUtil.getAttr(channel,NettyUtil.IP));
//        applicationEventPublisher.publishEvent(new UserOnlineEvent(this, user));
        //更新上线列表
        online(channel, user.getId());
        //返回给用户登录成功
        boolean hasPower = iRoleService.hasPower(user.getId(), RoleEnum.CHAT_MANAGER);
        //发送给对应的用户
        sendMsg(channel, WSAdapter.buildLoginSuccessResp(user, token, hasPower));
        //发送用户上线事件
        boolean online = userCache.isOnline(user.getId());
        if (!online) {
            user.setLastOptTime(new Date());
            //设置IP
            log.info("设置IP:"+NettyUtil.getAttr(channel, NettyUtil.IP));
            user.refreshIp(NettyUtil.getAttr(channel, NettyUtil.IP));
            applicationEventPublisher.publishEvent(new UserOnlineEvent(this, user));
        }
    }

    /**
     * 获取不重复的登录的code，微信要求最大不超过int的存储极限
     * 防止并发，可以给方法加上synchronize，也可以使用cas乐观锁
     *
     * @return
     */
    private Integer generateLoginCode(Channel channel) {
//        int inc;
//        do {
//            //本地cache时间必须比redis key过期时间短，否则会出现并发问题
//            inc = RedisUtils.integerInc(RedisKey.getKey(LOGIN_CODE), (int) EXPIRE_TIME.toMinutes(), TimeUnit.MINUTES);
//        } while (WAIT_LOGIN_MAP.asMap().containsKey(inc));
//        //储存一份在本地
//        WAIT_LOGIN_MAP.put(inc, channel);
//        return inc;
        Integer code;
        do {
            code = RandomUtil.randomInt(Integer.MAX_VALUE);
        }while (Objects.nonNull(WAIT_LOGIN_MAP.asMap().putIfAbsent(code,channel)));
        return code;
    }
    /**
     * 给本地channel发送消息
     *
     * @param channel
     * @param wsBaseResp
     */
    private void sendMsg(Channel channel, WSBaseResp<?> wsBaseResp) {
        channel.writeAndFlush(new TextWebSocketFrame(JSONUtil.toJsonStr(wsBaseResp)));

    }
    @Override
    public void sendToUid(WSBaseResp<?> wsBaseResp, Long uid) {
        CopyOnWriteArrayList<Channel> channels = ONLINE_UID_MAP.get(uid);
        if (CollectionUtil.isEmpty(channels)) {
            log.info("用户：{}不在线", uid);
            return;
        }
        channels.forEach(channel -> {
            threadPoolTaskExecutor.execute(() -> sendMsg(channel, wsBaseResp));
        });
    }



    /**
     * 如果在线列表不存在，就先把该channel放进在线列表
     *
     * @param channel
     * @return
     */
    private WSChannelExtraDTO getOrInitChannelExt(Channel channel) {
        WSChannelExtraDTO wsChannelExtraDTO =
                ONLINE_WS_MAP.getOrDefault(channel, new WSChannelExtraDTO());
        WSChannelExtraDTO old = ONLINE_WS_MAP.putIfAbsent(channel, wsChannelExtraDTO);
        return ObjectUtil.isNull(old) ? wsChannelExtraDTO : old;
    }

    /**
     * 用户上线
     */
    private void online(Channel channel, Long uid) {
        log.info("用户 {} 上线，通道: {}", uid, channel.id());
        getOrInitChannelExt(channel).setUid(uid);
        ONLINE_UID_MAP.putIfAbsent(uid, new CopyOnWriteArrayList<>());
        ONLINE_UID_MAP.get(uid).add(channel);
        NettyUtil.setAttr(channel, NettyUtil.UID, uid);
        log.info("用户 {} 当前在线通道数: {}", uid, ONLINE_UID_MAP.get(uid).size());
    }

    /**
     * 用户下线
     * return 是否全下线成功
     */
    private boolean offline(Channel channel, Optional<Long> uidOptional) {
        log.info("通道下线: {}", channel.id());
        ONLINE_WS_MAP.remove(channel);
        if (uidOptional.isPresent()) {
            Long uid = uidOptional.get();
            CopyOnWriteArrayList<Channel> channels = ONLINE_UID_MAP.get(uid);
            if (CollectionUtil.isNotEmpty(channels)) {
                channels.removeIf(ch -> Objects.equals(ch, channel));
                log.info("用户 {} 下线后剩余通道数: {}", uid, channels.size());
            }
            return CollectionUtil.isEmpty(ONLINE_UID_MAP.get(uid));
        }
        return true;
    }

}
