package com.auth.permission.dto;

import lombok.Data;

@Data
public class CheckAccessResponse {
    private Boolean permitted;
    private String message;
}

