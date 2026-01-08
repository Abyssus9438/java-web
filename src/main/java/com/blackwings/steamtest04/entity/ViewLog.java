package com.blackwings.steamtest04.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewLog {
    Integer id;
    Integer userId;
    Integer gameId;
    LocalDateTime createdAt;
}
