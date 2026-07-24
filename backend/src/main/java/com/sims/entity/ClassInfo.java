package com.sims.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("class_info")
public class ClassInfo {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long collegeId;
    private Long divisionId;
    private Long majorId;
    private String name;
    private Integer grade;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
