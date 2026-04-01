package com.family.order.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class StatisticsOverviewDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalOrders;
    private Integer totalDishes;
    private Integer memberCount;
    private List<DailyMealStatsDTO> dailyStats;
    private List<DishRankingDTO> dishRankings;
    private List<UserPreferenceDTO> userPreferences;
    private Map<String, Integer> mealTypeStats;
    private Map<String, Integer> categoryStats;
}
