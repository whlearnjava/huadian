package com.itheima.huadianchat.common.chat.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.itheima.huadianchat.common.chat.domain.entity.Message;
import org.apache.ibatis.annotations.Mapper;


/**
 * <p>
 * 消息表 Mapper 接口
 * </p>
 *
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {

}
