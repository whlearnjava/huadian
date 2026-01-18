package com.itheima.huadianchat.common.chat.domain.vo.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PointsStatisticsVO {
    @ApiModelProperty("获取积分方式")
    private Integer type;

    @ApiModelProperty("今日已获取积分值")
    private Integer points;

    @ApiModelProperty("单日积分上上限")
    private Integer maxPoints;
}
