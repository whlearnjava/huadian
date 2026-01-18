package com.itheima.huadianchat.common.chat.service;

import com.itheima.huadianchat.common.chat.domain.vo.response.PointsStatisticsVO;
import com.itheima.huadianchat.common.chat.domain.vo.response.SignResultVO;

import java.util.List;

public interface ISignRecordService {
     SignResultVO addSignRecord();

     Byte[] querySignRecords();

     List<PointsStatisticsVO> queryMyPointToday();
}
