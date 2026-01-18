package com.itheima.huadianchat.common.user.service;

import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.service.WxOAuth2Service;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;

/**
 * ClassName: WxMsgService
 * Package: com.itheima.huadianchat.common.user.service.impl
 * Description:
 *
 * @Author 看到风
 * @Create 2025/2/17 21:08
 * @Version 1.0
 */
public interface WxMsgService {

     WxMpXmlOutMessage scan(WxMpService wxMpService, WxMpXmlMessage wxMpXmlMessage);

     String getEventKey(WxMpXmlMessage wxMpXmlMessage);

     public void authorize(WxOAuth2UserInfo wxOAuth2UserInfo);
}
