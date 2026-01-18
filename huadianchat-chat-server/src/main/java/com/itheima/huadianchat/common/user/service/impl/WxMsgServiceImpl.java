package com.itheima.huadianchat.common.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.itheima.huadianchat.common.chat.dao.GroupMemberDao;
import com.itheima.huadianchat.common.chat.domain.entity.GroupMember;
import com.itheima.huadianchat.common.chat.domain.vo.request.member.MemberAddReq;
import com.itheima.huadianchat.common.chat.service.RoomAppService;
import com.itheima.huadianchat.common.chat.service.RoomService;
import com.itheima.huadianchat.common.user.dao.UserDao;
import com.itheima.huadianchat.common.user.domain.entity.User;
import com.itheima.huadianchat.common.user.service.UserService;
import com.itheima.huadianchat.common.user.service.WebSocketService;
import com.itheima.huadianchat.common.user.service.WxMsgService;
import com.itheima.huadianchat.common.user.service.adapter.TextBuilder;
import com.itheima.huadianchat.common.user.service.adapter.UserAdapter;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Description: 处理与微信api的交互逻辑
 * Date: 2023-03-19
 */
@Service
@Slf4j
public class WxMsgServiceImpl implements WxMsgService {
    /**
     * 用户的openId和前端登录场景code的映射关系
     */
    private  static final ConcurrentHashMap<String, Integer> WAIT_AUTHORIZE_MAP = new ConcurrentHashMap<>();
    private static final String URL = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=%s&redirect_uri=%s&response_type=code&scope=snsapi_userinfo&state=STATE#wechat_redirect";
    @Value("${wx.mp.callback}")
    private String callback;
    @Autowired
    private UserDao userDao;
    @Autowired
    private UserService userService;

    @Autowired
    private WebSocketService webSocketService;


    @Autowired
    private GroupMemberDao groupMemberDao;



    //用户扫码成功
    public WxMpXmlOutMessage scan(WxMpService wxMpService, WxMpXmlMessage wxMpXmlMessage) {
        String openid = wxMpXmlMessage.getFromUser();
        Integer loginCode = Integer.parseInt(getEventKey(wxMpXmlMessage));
        if(Objects.isNull(loginCode)){
            return null;
        }
        User user = userDao.getByOpenId(openid);
        boolean registered = Objects.nonNull(user);
        boolean authorized = registered&&StringUtils.isNotBlank(user.getAvatar());
        //用户已经注册并授权
        if(registered&&authorized){
            //走登陆成功逻辑 通过code找到给channel推送的消息
            webSocketService.scanLoginSuccess(loginCode,user.getId());
        }
        //用户未注册，就先注册
        if(!registered){
            User insert = UserAdapter.buildUser(openid);
            userService.register(insert);
        }

        //推送链接用户授权
        WAIT_AUTHORIZE_MAP.put(openid,loginCode);
        //扫码中
        webSocketService.waitAuthorize(loginCode);

        String skipUrl = String.format(URL, wxMpService.getWxMpConfigStorage().getAppId(), URLEncoder.encode(callback + "/wx/portal/public/callBack"));
        WxMpXmlOutMessage.TEXT().build();
        log.info("准备返回："+skipUrl);
        return new TextBuilder().build("请点击链接授权：<a href=\"" + skipUrl + "\">登录</a>", wxMpXmlMessage, wxMpService);

    }




    //获取code
    public String getEventKey(WxMpXmlMessage wxMpXmlMessage) {
        //扫码关注的渠道事件有前缀，需要去除
        return wxMpXmlMessage.getEventKey().replace("qrscene_", "");
    }

    @Autowired
    private RoomAppService roomService;
    @Override
    public void authorize(WxOAuth2UserInfo wxOAuth2UserInfo) {
            String openid = wxOAuth2UserInfo.getOpenid();
            User user = userDao.getByOpenId(openid);
            //更新用户信息
        if(StrUtil.isBlank(user.getAvatar())){
            fillUserInfo(user.getId(),wxOAuth2UserInfo);
        }

        //todo 加入群聊
        if(groupMemberDao.getMember(1L,user.getId())==null){

            groupMemberDao.save(GroupMember.builder()
                    .uid(user.getId())
                    .groupId(1L)
                    .role(3)
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build());
        }

        if(groupMemberDao.getMember(2L,user.getId())==null){
            groupMemberDao.save(GroupMember.builder()
                    .uid(user.getId())
                    .groupId(2L)
                    .role(3)
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build());
        }



        //通过code找到用户channle进行登录
        Integer remove = WAIT_AUTHORIZE_MAP.remove(openid);
        //授权登录 todo bug
        webSocketService.scanLoginSuccess(remove,user.getId());

    }

    private void fillUserInfo(Long uid, WxOAuth2UserInfo wxOAuth2UserInfo) {
        User user = UserAdapter.buildAuthorizeUser(uid,wxOAuth2UserInfo);
        userDao.updateById(user);
    }


}
