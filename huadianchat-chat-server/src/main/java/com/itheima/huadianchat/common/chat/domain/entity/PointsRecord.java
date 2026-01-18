package com.itheima.huadianchat.common.chat.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("points_record")
public class PointsRecord {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 积分方式
     * 1: 课程学习，2: 每日签到，3: 课程问答，4: 课程笔记，5: 课程评价
     */
    @TableField("type")
    private Integer type;

    /**
     * 积分值
     */
    @TableField("points")
    private Integer points;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;
}
