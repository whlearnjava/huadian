package com.itheima.huadianchat.common.common.event;

import com.itheima.huadianchat.common.user.domain.entity.UserApply;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * ClassName: UserApplyEvent
 * Package: com.itheima.huadianchat.common.common.event
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/3 22:43
 * @Version 1.0
 */
@Getter
public class UserApplyEvent extends ApplicationEvent {
    private UserApply userApply;

    public UserApplyEvent(Object source, UserApply userApply) {
        super(source);
        this.userApply = userApply;
    }
}
