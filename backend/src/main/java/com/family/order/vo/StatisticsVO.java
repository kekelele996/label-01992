package com.family.order.vo;

import java.util.List;

public class StatisticsVO {
    private Integer totalOrderCount;
    private Integer totalDishCount;
    private Integer totalUserCount;
    private List<DishRankVO> dishRanking;
    private List<UserPreferenceVO> userPreferences;
    private List<DailyOrderVO> dailyOrders;

    public StatisticsVO() {
    }

    public StatisticsVO(Integer totalOrderCount, Integer totalDishCount, Integer totalUserCount,
                        List<DishRankVO> dishRanking, List<UserPreferenceVO> userPreferences,
                        List<DailyOrderVO> dailyOrders) {
        this.totalOrderCount = totalOrderCount;
        this.totalDishCount = totalDishCount;
        this.totalUserCount = totalUserCount;
        this.dishRanking = dishRanking;
        this.userPreferences = userPreferences;
        this.dailyOrders = dailyOrders;
    }

    public Integer getTotalOrderCount() {
        return totalOrderCount;
    }

    public void setTotalOrderCount(Integer totalOrderCount) {
        this.totalOrderCount = totalOrderCount;
    }

    public Integer getTotalDishCount() {
        return totalDishCount;
    }

    public void setTotalDishCount(Integer totalDishCount) {
        this.totalDishCount = totalDishCount;
    }

    public Integer getTotalUserCount() {
        return totalUserCount;
    }

    public void setTotalUserCount(Integer totalUserCount) {
        this.totalUserCount = totalUserCount;
    }

    public List<DishRankVO> getDishRanking() {
        return dishRanking;
    }

    public void setDishRanking(List<DishRankVO> dishRanking) {
        this.dishRanking = dishRanking;
    }

    public List<UserPreferenceVO> getUserPreferences() {
        return userPreferences;
    }

    public void setUserPreferences(List<UserPreferenceVO> userPreferences) {
        this.userPreferences = userPreferences;
    }

    public List<DailyOrderVO> getDailyOrders() {
        return dailyOrders;
    }

    public void setDailyOrders(List<DailyOrderVO> dailyOrders) {
        this.dailyOrders = dailyOrders;
    }
}
