package com.itheima.huadianchat.common.chat.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.Year;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sign_record")
public class SignRecord {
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
     * 签到年份
     */
    @TableField("year")
    private Year year;

    /**
     * 签到月份
     */
    @TableField("month")
    private Integer month;

    /**
     * 签到日期
     */
    @TableField("date")
    private LocalDate date;

    /**
     * 是否补签
     */
    @TableField("is_backup")
    private Boolean isBackup;


}
