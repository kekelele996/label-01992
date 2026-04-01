package com.family.order.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class DailyMealStatsDTO {
    private LocalDate date;
    private String weekDay;
    private Integer breakfastCount;
    private Integer lunchCount;
    private Integer dinnerCount;
    private List<String> breakfastDishes;
    private List<String> lunchDishes;
    private List<String> dinnerDishes;
    private Map<String, Integer> dishFrequency;
}
