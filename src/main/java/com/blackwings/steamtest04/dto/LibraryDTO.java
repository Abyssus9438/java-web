package com.blackwings.steamtest04.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LibraryDTO {
    private Integer userId;
    private Integer gameId;
    private Integer purchasePrice;
}
