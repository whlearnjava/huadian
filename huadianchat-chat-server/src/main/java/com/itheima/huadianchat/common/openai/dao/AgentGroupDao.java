package com.itheima.huadianchat.common.openai.dao;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.huadianchat.common.chat.domain.entity.GroupMember;
import com.itheima.huadianchat.common.chat.domain.entity.RoomFriend;
import com.itheima.huadianchat.common.chat.mapper.RoomFriendMapper;
import com.itheima.huadianchat.common.openai.entity.AgentGroup;
import com.itheima.huadianchat.common.openai.mapper.AgentGroupMapper;
import org.aspectj.weaver.ast.Var;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ClassName: AgentGroupDao
 * Package: com.itheima.huadianchat.common.openai.dao
 * Description:
 *
 * @Author 看到风
 * @Create 2025/8/12 16:06
 * @Version 1.0
 */
@Service
public class AgentGroupDao extends ServiceImpl<AgentGroupMapper, AgentGroup> {

    public String getAgentText(Long groupId,Long uid) {
        AgentGroup agentGroup = lambdaQuery().eq(AgentGroup::getUid, uid)
                .eq(AgentGroup::getRoomId, groupId)
                .select(AgentGroup::getText)
                .one();
        return agentGroup.getText();
    }
}
