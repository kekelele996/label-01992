package com.family.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.family.order.dto.*;
import com.family.order.entity.OrderRecord;
import com.family.order.mapper.OrderItemMapper;
import com.family.order.mapper.OrderRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final OrderRecordMapper orderRecordMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserService userService;

    public StatisticsResponse getStatistics(Long familyId, LocalDate startDate, LocalDate endDate) {
        log.info("获取统计数据: familyId={}, startDate={}, endDate={}", familyId, startDate, endDate);

        List<DailyStatistics> dailyStats = getDailyStatistics(familyId, startDate, endDate);
        List<DishCount> popularDishes = getPopularDishes(familyId, startDate, endDate);
        List<UserPreference> userPreferences = getUserPreferences(familyId, startDate, endDate);

        return StatisticsResponse.builder()
                .dailyStats(dailyStats)
                .popularDishes(popularDishes)
                .userPreferences(userPreferences)
                .build();
    }

    private List<DailyStatistics> getDailyStatistics(Long familyId, LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> dailyDishes = orderItemMapper.selectDailyDishes(familyId, startDate, endDate);

        Map<LocalDate, List<DishCount>> dateToDishes = new HashMap<>();
        Map<LocalDate, Integer> dateToOrderCount = new HashMap<>();

        for (Map<String, Object> row : dailyDishes) {
            LocalDate date = ((java.sql.Date) row.get("meal_date")).toLocalDate();
            String dishName = (String) row.get("dish_name");
            Integer count = ((Number) row.get("count")).intValue();

            dateToDishes.computeIfAbsent(date, k -> new ArrayList<>())
                    .add(DishCount.builder().dishName(dishName).count(count).build());
        }

        List<OrderRecord> orders = orderRecordMapper.selectList(
                new LambdaQueryWrapper<OrderRecord>()
                        .eq(OrderRecord::getFamilyId, familyId)
                        .between(OrderRecord::getMealDate, startDate, endDate)
        );

        for (OrderRecord order : orders) {
            dateToOrderCount.merge(order.getMealDate(), 1, Integer::sum);
        }

        List<DailyStatistics> result = new ArrayList<>();
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            List<DishCount> dishes = dateToDishes.getOrDefault(currentDate, new ArrayList<>());
            Integer totalOrders = dateToOrderCount.getOrDefault(currentDate, 0);
            result.add(DailyStatistics.builder()
                    .date(currentDate)
                    .totalOrders(totalOrders)
                    .dishes(dishes)
                    .build());
            currentDate = currentDate.plusDays(1);
        }

        return result;
    }

    private List<DishCount> getPopularDishes(Long familyId, LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> popularDishes = orderItemMapper.selectPopularDishes(familyId, startDate, endDate);
        return popularDishes.stream()
                .map(row -> DishCount.builder()
                        .dishName((String) row.get("dish_name"))
                        .count(((Number) row.get("count")).intValue())
                        .build())
                .collect(Collectors.toList());
    }

    private List<UserPreference> getUserPreferences(Long familyId, LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> userPrefs = orderItemMapper.selectUserPreferences(familyId, startDate, endDate);

        Map<Long, UserPreference> userMap = new LinkedHashMap<>();

        for (Map<String, Object> row : userPrefs) {
            Long userId = ((Number) row.get("user_id")).longValue();
            String userName = (String) row.get("user_name");
            String avatar = (String) row.get("avatar");
            Integer orderCount = ((Number) row.get("order_count")).intValue();
            String dishName = (String) row.get("dish_name");
            Integer dishCount = ((Number) row.get("dish_count")).intValue();

            UserPreference pref = userMap.computeIfAbsent(userId, k ->
                    UserPreference.builder()
                            .userId(userId)
                            .userName(userName)
                            .avatar(avatar)
                            .totalOrders(orderCount)
                            .favoriteDishes(new ArrayList<>())
                            .build()
            );

            pref.getFavoriteDishes().add(DishCount.builder()
                    .dishName(dishName)
                    .count(dishCount)
                    .build());
        }

        return new ArrayList<>(userMap.values());
    }

    public void checkOwnerAndFamilyMember(Long userId, Long familyId) {
        userService.checkFamilyMember(userId, familyId);
        userService.checkOwner(userId, familyId);
    }
}
