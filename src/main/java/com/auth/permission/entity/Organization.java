package com.auth.permission.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Organization {
    private Long id;
    private String orgCode;
    private String orgName;
    private Long parentId;
    private String orgPath;
    private Integer level;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

