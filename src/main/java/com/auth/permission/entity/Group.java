package com.auth.permission.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Group {
    private Long id;
    private String groupCode;
    private String groupName;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

