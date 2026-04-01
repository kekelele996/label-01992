package com.family.order.vo;

import java.time.LocalDate;
import java.util.List;

public class DailyOrderVO {
    private LocalDate date;
    private Integer totalOrders;
    private List<String> dishNames;

    public DailyOrderVO() {
    }

    public DailyOrderVO(LocalDate date, Integer totalOrders, List<String> dishNames) {
        this.date = date;
        this.totalOrders = totalOrders;
        this.dishNames = dishNames;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Integer getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Integer totalOrders) {
        this.totalOrders = totalOrders;
    }

    public List<String> getDishNames() {
        return dishNames;
    }

    public void setDishNames(List<String> dishNames) {
        this.dishNames = dishNames;
    }
}
