package com.sims.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("student")
public class Student {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long classId;
    private String studentNo;
    private String name;
    private String gender;
    private Integer grade;
    private String phone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
