package com.auth.permission.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ResourceDTO {
    private Long id;
    
    @NotBlank(message = "资源标识不能为空")
    private String resourceKey;
    
    @NotBlank(message = "资源名称不能为空")
    private String resourceName;
    
    @NotBlank(message = "资源类型不能为空")
    private String resourceType;
    
    @NotNull(message = "权限策略ID不能为空")
    private Long policyId;
    
    private String description;
    
    private Integer status = 1;
}

