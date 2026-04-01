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
public class StatisticsResponse {
    private List<DailyStatistics> dailyStats;
    private List<DishCount> popularDishes;
    private List<UserPreference> userPreferences;
}
