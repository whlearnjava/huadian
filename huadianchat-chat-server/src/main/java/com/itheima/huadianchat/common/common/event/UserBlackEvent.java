package com.itheima.huadianchat.common.common.event;

import com.itheima.huadianchat.common.user.domain.entity.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * ClassName: UserBlackEvent
 * Package: com.itheima.huadianchat.common.common.event
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/2 17:49
 * @Version 1.0
 */
@Getter
public class UserBlackEvent extends ApplicationEvent {
    private final User user;

    public UserBlackEvent(Object source, User user) {
        super(source);
        this.user = user;
    }
}
