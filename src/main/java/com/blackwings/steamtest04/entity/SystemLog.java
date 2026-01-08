package com.blackwings.steamtest04.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SystemLog {
    private Integer id;
    private Integer userId;
    private String username;
    private String action; // 操作类型，如：VIEW_GAME, ADD_TO_CART, CREATE_ORDER等
    private String description; // 操作描述
    private String ip; // 用户IP地址
    private LocalDateTime createdAt;
}