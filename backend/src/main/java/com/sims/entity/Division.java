package com.sims.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("division")
public class Division {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long collegeId;
    private String name;
    private String code;
    private Integer programYears;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
