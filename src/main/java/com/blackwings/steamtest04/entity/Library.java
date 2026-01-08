package com.blackwings.steamtest04.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Library {
    private Integer id;
    private Integer userId;
    private Integer gameId;
    private LocalDateTime purchasedAt;
    private Integer purchasePrice;
}
