package com.itheima.huadianchat.common.strategy.service.algorithm.impl;


import com.itheima.huadianchat.common.common.constant.Constants;
import com.itheima.huadianchat.common.strategy.annotation.Strategy;
import com.itheima.huadianchat.common.strategy.model.vo.AwardRateVO;
import com.itheima.huadianchat.common.strategy.service.algorithm.BaseAlgorithm;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @description: 必中奖策略抽奖，排掉已经中奖的概率，重新计算中奖范围
 */
@Component("entiretyRateRandomDrawAlgorithm")
@Strategy(strategyMode = Constants.StrategyMode.ENTIRETY)
public class EntiretyRateRandomDrawAlgorithm extends BaseAlgorithm {

    @Override
    public String randomDraw(Long strategyId, List<String> excludeAwardIds) {

        BigDecimal differenceDenominator = BigDecimal.ZERO;

        // 排除掉不在抽奖范围的奖品ID集合
        List<AwardRateVO> differenceAwardRateList = new ArrayList<>();
        List<AwardRateVO> awardRateIntervalValList = awardRateInfoMap.get(strategyId);
        for (AwardRateVO awardRateInfo : awardRateIntervalValList) {
            String awardId = awardRateInfo.getAwardId();
            if (excludeAwardIds.contains(awardId)) {
                continue;
            }
            differenceAwardRateList.add(awardRateInfo);
            differenceDenominator = differenceDenominator.add(awardRateInfo.getAwardRate());
        }

        // 前置判断：奖品列表为0，返回NULL
        if (differenceAwardRateList.size() == 0) {
            return null;
        }

        // 前置判断：奖品列表为1，直接返回
        if (differenceAwardRateList.size() == 1) {
            return differenceAwardRateList.get(0).getAwardId();
        }

        // 获取随机概率值
        int randomVal = this.generateSecureRandomIntCode(100);

        // 循环获取奖品
        String awardId = null;
        int cursorVal = 0;
        for (AwardRateVO awardRateInfo : differenceAwardRateList) {
            int rateVal = awardRateInfo.getAwardRate().divide(differenceDenominator, 2, BigDecimal.ROUND_UP).multiply(new BigDecimal(100)).intValue();
            if (randomVal <= (cursorVal + rateVal)) {
                awardId = awardRateInfo.getAwardId();
                break;
            }
            cursorVal += rateVal;
        }

        // 返回中奖结果
        return awardId;
    }

}

/*

这两个语句分别在做两件事：先求“剩余奖品总概率”，再求“某个奖品在剩余池中的新占比（百分比）”。

differenceDenominator = differenceDenominator.add(awardRateInfo.getAwardRate())
作用：把“未被排除奖品”的原始概率累加起来。
它就是分母（total）。
例子：剩 A=0.2、B=0.3，则分母是 0.5。
awardRateInfo.getAwardRate().divide(differenceDenominator, 2, BigDecimal.ROUND_UP).multiply(new BigDecimal(100)).intValue()
作用：把当前奖品概率换算成“在剩余奖池里的百分比整数”。
数学上就是：当前奖品概率 / 剩余总概率 * 100。
例子（接上面）：
A：0.2 / 0.5 * 100 = 40
B：0.3 / 0.5 * 100 = 60
这样后面用 randomVal 在 1~100 落区间时，就能按“重分配后的比例”抽中。
补一句：这里用了 BigDecimal.ROUND_UP 和保留2位，存在边界累计误差风险（总和可能不严格等于100），生产里通常会做尾差修正。
 */
