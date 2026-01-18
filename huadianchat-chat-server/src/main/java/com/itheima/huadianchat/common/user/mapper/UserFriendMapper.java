package com.itheima.huadianchat.common.user.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.huadianchat.common.user.domain.entity.UserFriend;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户联系人表 Mapper 接口
 * </p>
 *
 * @author <a href="https://github.com/zongzibinbin">abin</a>
 * @since 2023-07-16
 */
@Mapper
public interface UserFriendMapper extends BaseMapper<UserFriend> {

}
