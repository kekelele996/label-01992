package com.family.order.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class UserPreferenceDTO {
    private Long userId;
    private String userName;
    private String avatar;
    private Integer orderCount;
    private List<String> favoriteDishes;
    private Map<String, Integer> mealTypeDistribution;
}
