package com.itheima.huadianchat.common.websocket;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.itheima.huadianchat.common.user.domain.enums.WSReqTypeEnum;
import com.itheima.huadianchat.common.user.domain.vo.request.ws.WSBaseReq;
import com.itheima.huadianchat.common.user.service.NettyUtil;
import com.itheima.huadianchat.common.user.service.WebSocketService;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Sharable
public class NettyWebSocketServerHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

   private WebSocketService webSocketService;


    private WebSocketService getService() {
        return SpringUtil.getBean(WebSocketService.class);
    }
    //连接事件
    @Override
    public void channelActive(ChannelHandlerContext ctx)throws Exception{
        this.webSocketService = getService();
        webSocketService.connect(ctx.channel());
    }

    // 当web客户端连接后，触发该方法
    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        this.webSocketService = getService();
    }

    /**
     * 取消绑定
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        // 可能出现业务判断离线后再次触发 channelInactive
        log.warn("触发 channelInactive 掉线![{}]", ctx.channel().id());
        userOffLine(ctx);
    }

    /**
     * 心跳检查  登陆事件
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof WebSocketServerProtocolHandler.HandshakeComplete) {
            log.info("握手完成");
            this.webSocketService.connect(ctx.channel());
            String token = NettyUtil.getAttr(ctx.channel(),NettyUtil.TOKEN);
            if(StringUtil.isNotBlank(token)){
                webSocketService.authorize(ctx.channel(),token);
            }
        }else if(evt instanceof IdleStateEvent){
            IdleStateEvent event = (IdleStateEvent) evt;
            if(event.state()==IdleState.READER_IDLE){//是读空闲，下线
                log.info("读空闲");
                //todo 用户下线
                userOffLine(ctx);
            }
        }
        super.userEventTriggered(ctx, evt);
    }

    //用户下线统一处理
    private void userOffLine(ChannelHandlerContext ctx) {

        this.webSocketService.removed(ctx.channel());
        ctx.channel().close();
    }



    // 读取客户端发送的请求报文
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {

        String text = msg.text();
        log.info("text:"+text);
        WSBaseReq wsBaseReq = JSONUtil.toBean(text,WSBaseReq.class);
        switch (WSReqTypeEnum.of(wsBaseReq.getType())){
            case AUTHORIZE :
                webSocketService.authorize(ctx.channel(),wsBaseReq.getData());//握手认证
                break;
            case HEARTBEAT:
                break;
            case LOGIN:
                log.info("请求二维码");
                this.webSocketService.handleLoginReq(ctx.channel());
                log.info("请求二维码 = " + msg.text());
                ctx.channel().writeAndFlush(new TextWebSocketFrame("123"));//返回数据 拿到的时时TextWebSocketFrame 返回也是
        }
    }
}
