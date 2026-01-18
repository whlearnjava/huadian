//import com.itheima.huadianchat.thread.pool.sdk.domain.model.entity.ThreadPoolConfigEntity;
//import com.itheima.thread.pool.test.Application;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.redisson.api.RTopic;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.junit4.SpringRunner;
//
//import javax.annotation.Resource;
//import java.util.concurrent.CountDownLatch;
//
///**
// * ClassName: ApiTest
// * Package: PACKAGE_NAME
// * Description:
// *
// * @Author 看到风
// * @Create 2025/8/11 17:27
// * @Version 1.0
// */
//@Slf4j
//@RunWith(SpringRunner.class)
//@SpringBootTest(classes = Application.class)
//public class ApiTest {
//    @Resource
//    private RTopic dynamicThreadPoolRedisTopic;
//
//    @Test(timeout = 5000)
//    public void test_dynamicThreadPoolRedisTopic() throws InterruptedException {
//        ThreadPoolConfigEntity config = new ThreadPoolConfigEntity(
//                "dynamic-thread-pool-test-app",
//                "threadPoolExecutor01"
//        );
//        config.setPoolSize(100);
//        config.setMaximumPoolSize(100);
//
//        dynamicThreadPoolRedisTopic.publish(config);
//        log.info("动态线程池配置已发布: {}", config);
//
//        // 短暂等待，确保消息被处理
//        Thread.sleep(2000);
//    }
//}
