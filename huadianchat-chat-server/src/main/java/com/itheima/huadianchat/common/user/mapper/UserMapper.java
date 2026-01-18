package com.itheima.huadianchat.common.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.huadianchat.common.user.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author 魏贺
 * @since 2025-02-13
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {


}
