import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;

/**
 * ClassName: RocketMQ
 * Package: PACKAGE_NAME
 * Description:
 *
 * @Author 看到风
 * @Create 2025/6/20 23:54
 * @Version 1.0
 */
public class RocketMQ {
    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Test
    public void test1 (){
        rocketMQTemplate.convertAndSend("test-topic", "Hello RocketMQ!");
        System.out.println("消息发送成功！");

    }

}
