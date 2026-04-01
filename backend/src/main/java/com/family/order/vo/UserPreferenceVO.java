package com.family.order.vo;

public class UserPreferenceVO {
    private Long userId;
    private String userName;
    private String avatar;
    private Integer orderCount;
    private String favoriteDish;

    public UserPreferenceVO() {
    }

    public UserPreferenceVO(Long userId, String userName, String avatar, Integer orderCount, String favoriteDish) {
        this.userId = userId;
        this.userName = userName;
        this.avatar = avatar;
        this.orderCount = orderCount;
        this.favoriteDish = favoriteDish;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Integer getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }

    public String getFavoriteDish() {
        return favoriteDish;
    }

    public void setFavoriteDish(String favoriteDish) {
        this.favoriteDish = favoriteDish;
    }
}
