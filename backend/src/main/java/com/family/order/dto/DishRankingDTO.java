package com.family.order.dto;

import lombok.Data;

@Data
public class DishRankingDTO {
    private String dishName;
    private Integer orderCount;
    private Integer ranking;
    private Double percentage;
    private Double ratio;
}
