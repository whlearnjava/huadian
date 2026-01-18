package com.itheima.huadianchat.common.chat.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.huadianchat.common.chat.domain.entity.GroupMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 群成员表 Mapper 接口
 * </p>
 *
 */
@Mapper
public interface GroupMemberMapper extends BaseMapper<GroupMember> {

}
