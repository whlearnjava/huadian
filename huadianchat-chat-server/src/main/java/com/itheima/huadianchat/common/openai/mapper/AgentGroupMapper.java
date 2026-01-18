package com.itheima.huadianchat.common.openai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.huadianchat.common.chat.domain.entity.RoomGroup;
import com.itheima.huadianchat.common.openai.entity.AgentGroup;
import org.apache.ibatis.annotations.Mapper;

/**
 * ClassName: AgentGroupMapper
 * Package: com.itheima.huadianchat.common.openai.mapper
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/12 16:06
 * @Version 1.0
 */
@Mapper
public interface AgentGroupMapper extends BaseMapper<AgentGroup> {
}
