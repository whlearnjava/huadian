package com.itheima.huadianchat.common.user.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClassName: WebChatRequestDTO
 * Package: com.itheima.huadianchat.common.user.domain.dto
 * Description:
 *
 * @Author 看到风
 * @Create 2025/2/14 16:25
 * @Version 1.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class WebChatRequestDTO {
    private String signature;
    private String timestamp;
    private String nonce;
    private String echostr;
}
