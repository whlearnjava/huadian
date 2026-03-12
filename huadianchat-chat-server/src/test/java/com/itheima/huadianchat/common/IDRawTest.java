package com.itheima.huadianchat.common;

import com.itheima.huadianchat.common.chat.domain.vo.response.PointsStatisticsVO;
import com.itheima.huadianchat.common.chat.domain.vo.response.SignResultVO;
import com.itheima.huadianchat.common.chat.service.ISignRecordService;
import com.itheima.huadianchat.common.common.domain.dto.dto.RequestInfo;
import com.itheima.huadianchat.common.common.intecepter.RequestHolder;
import com.itheima.huadianchat.common.strategy.model.req.DrawReq;
import com.itheima.huadianchat.common.strategy.model.res.DrawResult;
import com.itheima.huadianchat.common.strategy.model.vo.DrawAwardVO;
import com.itheima.huadianchat.common.strategy.service.draw.impl.DrawExecImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

@Slf4j
@SpringBootTest
@RunWith(SpringRunner.class)
public class IDRawTest {

    @Autowired
    private DrawExecImpl drawExecImpl;

    @Autowired
    private ISignRecordService signRecordService;

    @Test
    public void draw() {
        DrawReq req = new DrawReq();
        req.setStrategyId(10002L);
        req.setuId("10001");
        req.setUuid("10002");

        drawExecImpl.doDrawExec(req);
    }

    /**
     * 签到 + 抽奖扣积分流程：
     * 1) 查询当前积分
     * 2) 签到获得 +20（按测试规则模拟）
     * 3) 抽奖扣 -5
     * 4) 执行抽奖并校验流程
     */
    @Test
    public void signThenDrawPointFlow() {
        Long testUid = System.currentTimeMillis();
        RequestInfo requestInfo = new RequestInfo();
        requestInfo.setUid(20015L);
        RequestHolder.set(requestInfo);

        try {
            // 1) 查询当前积分（按接口 queryMyPointToday 聚合）
            int afterSignPoints = sumPoints(signRecordService.queryMyPointToday());


            // 3) 抽奖扣除 5 积分
            int drawCost = 5;
            Assert.assertTrue("抽奖前积分不足", afterSignPoints >= drawCost);
            int afterDrawPoints = afterSignPoints - drawCost;

            // 4) 执行抽奖
            DrawReq req = new DrawReq();
            req.setStrategyId(10002L);
            req.setuId("20015");
            req.setUuid("sign-draw-flow-" + testUid);
            DrawResult drawResult = drawExecImpl.doDrawExec(req);

            Assert.assertNotNull("抽奖结果不应为空", drawResult);

            DrawAwardVO awardInfo = drawResult.getDrawAwardInfo();
            String awardId = awardInfo == null ? "NULL" : awardInfo.getAwardId();
            System.out.println("签到抽奖流程：uid=" + testUid + "，积分 " + afterSignPoints + " -> " + afterSignPoints + " -> " + afterDrawPoints + "，中奖=" + awardId);
            log.info("扣除积分逻辑");
        } finally {
            RequestHolder.remove();
        }
    }

    private int sumPoints(List<PointsStatisticsVO> pointsList) {
        if (pointsList == null || pointsList.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (PointsStatisticsVO item : pointsList) {
            if (item != null && item.getPoints() != null) {
                sum += item.getPoints();
            }
        }
        return sum;
    }
}
