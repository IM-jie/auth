package com.auth.permission.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class GetAuthorizedListRequest {
    @NotNull(message = "用户ID不能为空")
    private Long subjectId;
    
    @NotBlank(message = "资源类型不能为空")
    private String resourceType;
    
    @NotBlank(message = "操作类型不能为空")
    private String action; // USE, VISIBILITY
}

