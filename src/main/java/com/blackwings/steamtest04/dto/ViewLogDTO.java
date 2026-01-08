package com.blackwings.steamtest04.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewLogDTO {
    @JsonProperty("game_id")
    private Integer gameId;

    @JsonProperty("user_id")
    private Integer userId;
}
