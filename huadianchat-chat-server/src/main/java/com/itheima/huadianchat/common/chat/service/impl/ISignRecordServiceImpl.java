package com.itheima.huadianchat.common.chat.service.impl;


import com.itheima.huadianchat.common.chat.domain.entity.PointsRecord;
import com.itheima.huadianchat.common.chat.domain.vo.response.PointsStatisticsVO;
import com.itheima.huadianchat.common.chat.domain.vo.response.SignResultVO;
import com.itheima.huadianchat.common.chat.mapper.PointsRecordMapper;
import com.itheima.huadianchat.common.chat.service.ISignRecordService;
import com.itheima.huadianchat.common.common.constant.RedisKey;
import com.itheima.huadianchat.common.common.exception.BusinessException;
import com.itheima.huadianchat.common.common.intecepter.RequestHolder;
import com.itheima.huadianchat.common.common.utils.CollUtils;
import com.itheima.huadianchat.common.common.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ISignRecordServiceImpl implements ISignRecordService {
    private final StringRedisTemplate redisTemplate;

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Override
    public SignResultVO addSignRecord() {
        //1.签到
        //1.1获得当前登录的用户
        Long userId = RequestHolder.get().getUid();

        //1.2获得当前的日期
        LocalDate now = LocalDate.now();
        //1.3拼接key
        String key = RedisKey.getKey(RedisKey.SIGN_RECORD_KEY_PREFIX, userId, DateUtils.format(now, DateUtils.SIGN_DATE_SUFFIX_FORMATTER));
        //1.4计算offset
        int offset = now.getDayOfMonth() - 1;
        //1.5保存
        Boolean result = redisTemplate.opsForValue().setBit(key, offset, true);
        if (BooleanUtils.isTrue(result)) {
            throw new BusinessException("不允许重复签到！");
        }
        //2.统计连续签到的天数
        int signDays = countSignDays(key, now.getDayOfMonth());
        int rewardPoints = 0;

        //额外奖励
        switch (signDays) {
            case 7:
                rewardPoints = 10;
                break;
            case 14:
                rewardPoints = 20;
                break;
            case 28:
                rewardPoints = 40;
                break;
        }

        //3.TODO 积分功能
        addPointRecord(userId,1,5+rewardPoints);

        //4.封装vo,返回
        SignResultVO vo = new SignResultVO();
        vo.setSignDays(signDays);
        vo.setRewardPoints(5+rewardPoints);
        return vo;
    }

    @Override
    public Byte[] querySignRecords() {
        //1.获取当前用户
        Long userId = RequestHolder.get().getUid();
        //2.获得当前日期
        LocalDate now = LocalDate.now();
        int dayOfMonth = now.getDayOfMonth();
        //3.执行bitfield 202303:3  get  u29  0, 获得截止到当前日期的签到数(10进制)
        String key = RedisKey.SIGN_RECORD_KEY_PREFIX + userId + DateUtils.format(now, DateUtils.SIGN_DATE_SUFFIX_FORMATTER);
        List<Long> result = redisTemplate.opsForValue().bitField(key, BitFieldSubCommands.create().get(BitFieldSubCommands.BitFieldType.unsigned(dayOfMonth)).valueAt(0));
        if (CollUtils.isEmpty(result)) {
            return new Byte[0];
        }
        int num = result.get(0).intValue();
        //4.循环
        Byte[] bytes = new Byte[dayOfMonth];
        int pos = dayOfMonth - 1;
        while (pos >= 0) {
            bytes[pos] = (byte) (num & 1);
            pos--;
            num >>>= 1;
        }
        return bytes;
    }

    @Override
    public List<PointsStatisticsVO> queryMyPointToday() {
        //1.获得当前用户
        Long userId = RequestHolder.get().getUid();
        //2.获得今天的时间
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime begin = DateUtils.getDayStartTime(now);
        LocalDateTime end = DateUtils.getDayEndTime(now);
        //3.调用Dao查询
        List<PointsRecord> pointsRecordList  = recordMapper.queryMyPointToday(userId,begin,end);
        if(CollUtils.isEmpty(pointsRecordList)){
            return CollUtils.emptyList();
        }

        //4.封装VO
        List<PointsStatisticsVO> voList = new ArrayList<>();
        for (PointsRecord pointsRecord : pointsRecordList) {
            PointsStatisticsVO vo = new PointsStatisticsVO();
            vo.setType(pointsRecord.getType());
            vo.setPoints(pointsRecord.getPoints());
            vo.setMaxPoints(10);
            voList.add(vo);
        }
        return voList;
    }

    private int countSignDays(String key, int len) {
        //bitfield 202303:3  get  u29  0
        //1.执行bitfield
        List<Long> result = redisTemplate.opsForValue().bitField(key,
                BitFieldSubCommands.create().get(BitFieldSubCommands.BitFieldType.unsigned(len)).valueAt(0));
        if (result.isEmpty()) {
            return 0;
        }

        //2.取出结果
        int num = result.get(0).intValue(); //10进度数

        int count = 0;
        // 3.循环，与1做与运算，得到最后一个bit，判断是否为0，为0则终止，为1则继续
        while ((num & 1) == 1) {
            //4.计算器+1
            count++;
            //5.把数字右移一位，最后一位被舍弃，倒数第二位成了最后一位
            num >>>=1; //右移一位
        }
        return count;
    }

    @Autowired
    PointsRecordMapper recordMapper;
    public void addPointRecord(Long userId, Integer type, Integer points) {
        int maxPoints = 100;
        int realPoints = points;

        if (maxPoints > 0) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime begin = DateUtils.getDayStartTime(now);
            LocalDateTime end = DateUtils.getDayEndTime(now); // 注意：应该用结束时间，而非再次调用 getDayStartTime

            // 查询今日积分，可能为 null
            Integer todayPointObj = recordMapper.queryUserTodayPoint(userId, type, begin, end);
            int todayPoint = todayPointObj != null ? todayPointObj : 0; // 处理 null

            if (todayPoint >= maxPoints) {
                return;
            }
            if (todayPoint + points > maxPoints) {
                realPoints = maxPoints - todayPoint;
            }

            PointsRecord record = new PointsRecord();
            record.setUserId(userId);
            record.setType(type);
            record.setPoints(realPoints);
            record.setCreateTime(new Date());
            recordMapper.insertPointsRecord(record);
        }
    }

}
