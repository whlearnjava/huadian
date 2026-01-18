package com.itheima.huadianchat.common.chat.controller;

import com.itheima.huadianchat.common.chat.domain.vo.response.PointsStatisticsVO;
import com.itheima.huadianchat.common.chat.domain.vo.response.SignResultVO;
import com.itheima.huadianchat.common.chat.service.ISignRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Api(tags = "签到相关接口")
@RestController
@RequestMapping("/capi/sign-records")
@RequiredArgsConstructor
public class SignRecordController {
    private final ISignRecordService signRecordService;

    @PostMapping
    public SignResultVO addSignRecord() {
        return signRecordService.addSignRecord();
    }

    @GetMapping
    @ApiOperation("查询签到记录")
    public Byte[] querySignRecords(){
        return signRecordService.querySignRecords();
    }

    @GetMapping("/points/today")
    @ApiOperation("查询今日积分情况")
    public List<PointsStatisticsVO> queryMyPointToday(){
        return signRecordService.queryMyPointToday();
    }
}
