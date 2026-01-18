package com.itheima.huadianchat.common.user.dao;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.huadianchat.common.user.domain.entity.Role;
import com.itheima.huadianchat.common.user.mapper.RoleMapper;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 角色表 服务实现类
 * </p>
 *
 */
@Service
public class RoleDao extends ServiceImpl<RoleMapper, Role> {

}
