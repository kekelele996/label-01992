package com.family.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreference {
    private Long userId;
    private String userName;
    private String avatar;
    private Integer totalOrders;
    private List<DishCount> favoriteDishes;
}
