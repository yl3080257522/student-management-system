package com.sims.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("course")
public class Course {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long collegeId;
    private Long teacherId;
    private String name;
    private String code;
    private BigDecimal credit;
    private String term;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
