package com.itheima.huadianchat.common.user.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.huadianchat.common.user.domain.entity.UserApply;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户申请表 Mapper 接口
 * </p>
 *
 * @author <a href="https://github.com/zongzibinbin">abin</a>
 * @since 2023-07-16
 */
@Mapper
public interface UserApplyMapper extends BaseMapper<UserApply> {

}
