package com.blackwings.steamtest04.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameDTO {
    Integer id;
    String name;
    String img;
    Integer price;
    Integer productId;
    String shortDescription;
    String introduction;

    String productName;    // 小类名称
    String categoryName;   // 大类名称
}
