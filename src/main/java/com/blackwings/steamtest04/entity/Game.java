package com.blackwings.steamtest04.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.annotations.Select;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Game {
    Integer id;
    String name;
    String img;
    Integer price;
    Integer productId;
    String shortDescription;
    String introduction;

}
