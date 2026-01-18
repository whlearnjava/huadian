package com.itheima.huadianchat.common.chat.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.huadianchat.common.chat.domain.entity.WxMsg;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 微信消息表 Mapper 接口
 * </p>
 *
 */
@Mapper
public interface WxMsgMapper extends BaseMapper<WxMsg> {

}
