package com.itheima.huadianchat.common.user.service;

import com.itheima.huadianchat.common.user.domain.enums.WSBaseResp;
import io.netty.channel.Channel;

/**
 * ClassName: WebSocketService
 * Package: com.itheima.huadianchat.common.user.service
 * Description:
 *
 * @Author 看到风
 * @Create 2025/2/14 11:07
 * @Version 1.0
 */
public interface WebSocketService {
    /**
     * 处理所有ws连接的事件
     */
    void connect(Channel channel);

    /**
     * 处理用户登录请求，需要返回一张带code的二维码
     */
    void handleLoginReq(Channel channel);

    /**
     * 处理ws断开连接的事件
     */
    void removed(Channel channel);

    void scanLoginSuccess(Integer loginCode, Long id);

    void waitAuthorize(Integer loginCode);

    void authorize(Channel channel, String data);

    /**
     * 推动消息给所有在线的人
     */
    void sendToAllOnline(WSBaseResp<?> wsBaseResp, Long skipUid);

    void sendToUid(WSBaseResp<?> wsBaseResp, Long uid);
}
