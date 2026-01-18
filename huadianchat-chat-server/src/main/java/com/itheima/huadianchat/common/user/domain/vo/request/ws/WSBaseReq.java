package com.itheima.huadianchat.common.user.domain.vo.request.ws;

import lombok.Data;

/**
 * Description: websocket前端请求体
 */
@Data
public class WSBaseReq {
    /**
     * 请求类型 1.请求登录二维码，2心跳检测
     *
     * @see com.itheima.huadianchat.common.user.domain.enums.WSReqTypeEnum
     */
    private Integer type;

    /**
     * 每个请求包具体的数据，类型不同结果不同
     */
    private String data;
}
