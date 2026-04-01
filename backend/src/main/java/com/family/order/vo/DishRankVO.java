package com.family.order.vo;

public class DishRankVO {
    private Long dishId;
    private String dishName;
    private Integer orderCount;

    public DishRankVO() {
    }

    public DishRankVO(Long dishId, String dishName, Integer orderCount) {
        this.dishId = dishId;
        this.dishName = dishName;
        this.orderCount = orderCount;
    }

    public Long getDishId() {
        return dishId;
    }

    public void setDishId(Long dishId) {
        this.dishId = dishId;
    }

    public String getDishName() {
        return dishName;
    }

    public void setDishName(String dishName) {
        this.dishName = dishName;
    }

    public Integer getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }
}
