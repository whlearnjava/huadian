package com.itheima.huadianchat.common.user.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.huadianchat.common.user.domain.entity.UserEmoji;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表情包 Mapper
 *
 * @author: WuShiJie
 * @createTime: 2023/7/3 14:24
 */
@Mapper
public interface UserEmojisMapper extends BaseMapper<UserEmoji> {
}
