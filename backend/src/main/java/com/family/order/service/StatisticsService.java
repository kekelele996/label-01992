package com.family.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.family.order.common.ForbiddenException;
import com.family.order.dto.*;
import com.family.order.entity.*;
import com.family.order.mapper.DishMapper;
import com.family.order.mapper.OrderItemMapper;
import com.family.order.mapper.OrderRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final OrderRecordMapper orderRecordMapper;
    private final OrderItemMapper orderItemMapper;
    private final DishMapper dishMapper;
    private final UserService userService;

    public StatisticsOverviewDTO getWeeklyStatistics(Long familyId, Long operatorId) {
        userService.checkOwner(operatorId, familyId);
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.with(DayOfWeek.MONDAY);
        return buildStatisticsOverview(familyId, startDate, endDate, "周");
    }

    public StatisticsOverviewDTO getMonthlyStatistics(Long familyId, Long operatorId) {
        userService.checkOwner(operatorId, familyId);
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.withDayOfMonth(1);
        return buildStatisticsOverview(familyId, startDate, endDate, "月");
    }

    public StatisticsOverviewDTO getStatisticsByDateRange(Long familyId, Long operatorId,
                                                          LocalDate startDate, LocalDate endDate) {
        userService.checkOwner(operatorId, familyId);
        if (startDate == null || endDate == null) {
            throw new ForbiddenException("请指定起止日期");
        }
        if (startDate.isAfter(endDate)) {
            throw new ForbiddenException("开始日期不能晚于结束日期");
        }
        return buildStatisticsOverview(familyId, startDate, endDate, "自定义");
    }

    private StatisticsOverviewDTO buildStatisticsOverview(Long familyId, LocalDate startDate,
                                                          LocalDate endDate, String periodType) {
        List<OrderRecord> orders = orderRecordMapper.selectList(
                new LambdaQueryWrapper<OrderRecord>()
                        .eq(OrderRecord::getFamilyId, familyId)
                        .between(OrderRecord::getMealDate, startDate, endDate)
        );

        if (orders.isEmpty()) {
            return buildEmptyOverview(startDate, endDate);
        }

        List<Long> orderIds = orders.stream().map(OrderRecord::getId).collect(Collectors.toList());
        List<OrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, orderIds)
        );

        StatisticsOverviewDTO overview = new StatisticsOverviewDTO();
        overview.setStartDate(startDate);
        overview.setEndDate(endDate);
        overview.setTotalOrders(orders.size());
        overview.setTotalDishes(orderItems.size());

        List<User> members = userService.getFamilyMembers(familyId);
        overview.setMemberCount(members.size());

        overview.setDailyStats(buildDailyStats(orders, orderItems, startDate, endDate));
        overview.setDishRankings(buildDishRankings(orderItems));
        overview.setUserPreferences(buildUserPreferences(orders, orderItems, members));
        overview.setMealTypeStats(buildMealTypeStats(orders));
        overview.setCategoryStats(buildCategoryStats(orderItems, familyId));

        return overview;
    }

    private StatisticsOverviewDTO buildEmptyOverview(LocalDate startDate, LocalDate endDate) {
        StatisticsOverviewDTO overview = new StatisticsOverviewDTO();
        overview.setStartDate(startDate);
        overview.setEndDate(endDate);
        overview.setTotalOrders(0);
        overview.setTotalDishes(0);
        overview.setMemberCount(0);
        overview.setDailyStats(new ArrayList<>());
        overview.setDishRankings(new ArrayList<>());
        overview.setUserPreferences(new ArrayList<>());
        overview.setMealTypeStats(new HashMap<>());
        overview.setCategoryStats(new HashMap<>());
        return overview;
    }

    private List<DailyMealStatsDTO> buildDailyStats(List<OrderRecord> orders, List<OrderItem> orderItems,
                                                    LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, List<OrderRecord>> ordersByDate = orders.stream()
                .collect(Collectors.groupingBy(OrderRecord::getMealDate));

        Map<Long, List<OrderItem>> itemsByOrderId = orderItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        List<DailyMealStatsDTO> dailyStats = new ArrayList<>();

        LocalDate date = startDate;
        while (!date.isAfter(endDate)) {
            DailyMealStatsDTO stat = new DailyMealStatsDTO();
            stat.setDate(date);
            stat.setWeekDay(getWeekDayName(date.getDayOfWeek()));

            List<OrderRecord> dayOrders = ordersByDate.getOrDefault(date, new ArrayList<>());
            List<OrderRecord> breakfastOrders = filterByMealType(dayOrders, 1);
            List<OrderRecord> lunchOrders = filterByMealType(dayOrders, 2);
            List<OrderRecord> dinnerOrders = filterByMealType(dayOrders, 3);

            stat.setBreakfastCount(breakfastOrders.size());
            stat.setLunchCount(lunchOrders.size());
            stat.setDinnerCount(dinnerOrders.size());

            stat.setBreakfastDishes(getDistinctDishes(breakfastOrders, itemsByOrderId));
            stat.setLunchDishes(getDistinctDishes(lunchOrders, itemsByOrderId));
            stat.setDinnerDishes(getDistinctDishes(dinnerOrders, itemsByOrderId));

            Map<String, Integer> dishFrequency = new HashMap<>();
            dayOrders.forEach(o -> {
                List<OrderItem> items = itemsByOrderId.getOrDefault(o.getId(), new ArrayList<>());
                items.forEach(item -> {
                    dishFrequency.merge(item.getDishName(), item.getQuantity(), Integer::sum);
                });
            });
            stat.setDishFrequency(dishFrequency);

            dailyStats.add(stat);
            date = date.plusDays(1);
        }

        return dailyStats;
    }

    private List<DishRankingDTO> buildDishRankings(List<OrderItem> orderItems) {
        Map<String, Integer> dishCount = orderItems.stream()
                .collect(Collectors.groupingBy(
                        OrderItem::getDishName,
                        Collectors.summingInt(OrderItem::getQuantity)
                ));

        if (dishCount.isEmpty()) {
            return new ArrayList<>();
        }

        int total = orderItems.size();
        int maxCount = Collections.max(dishCount.values());

        return dishCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .map(entry -> {
                    DishRankingDTO dto = new DishRankingDTO();
                    dto.setDishName(entry.getKey());
                    dto.setOrderCount(entry.getValue());
                    dto.setPercentage(maxCount > 0 ? Math.round(entry.getValue() * 10000.0 / maxCount) / 100.0 : 0);
                    dto.setRatio(total > 0 ? Math.round(entry.getValue() * 10000.0 / total) / 100.0 : 0);
                    return dto;
                })
                .peek(dto -> dto.setRanking(dishCount.entrySet().stream()
                        .filter(e -> e.getValue() > dto.getOrderCount())
                        .mapToInt(e -> 1)
                        .sum() + 1))
                .collect(Collectors.toList());
    }

    private List<UserPreferenceDTO> buildUserPreferences(List<OrderRecord> orders, List<OrderItem> orderItems,
                                                         List<User> members) {
        Map<Long, User> userMap = members.stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        Map<Long, List<OrderRecord>> ordersByUser = orders.stream()
                .collect(Collectors.groupingBy(OrderRecord::getUserId));

        Map<Long, List<OrderItem>> itemsByOrderId = orderItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        List<UserPreferenceDTO> preferences = new ArrayList<>();

        for (Map.Entry<Long, List<OrderRecord>> entry : ordersByUser.entrySet()) {
            Long userId = entry.getKey();
            User user = userMap.get(userId);
            if (user == null) continue;

            List<OrderRecord> userOrders = entry.getValue();
            List<OrderItem> userItems = userOrders.stream()
                    .flatMap(o -> itemsByOrderId.getOrDefault(o.getId(), new ArrayList<>()).stream())
                    .collect(Collectors.toList());

            UserPreferenceDTO dto = new UserPreferenceDTO();
            dto.setUserId(userId);
            dto.setUserName(user.getNickname());
            dto.setAvatar(user.getAvatar());
            dto.setOrderCount(userOrders.size());

            Map<String, Integer> dishCount = userItems.stream()
                    .collect(Collectors.groupingBy(
                            OrderItem::getDishName,
                            Collectors.summingInt(OrderItem::getQuantity)
                    ));

            dto.setFavoriteDishes(dishCount.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(5)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList()));

            Map<String, Integer> mealTypeDist = new HashMap<>();
            mealTypeDist.put("早餐", Math.toIntExact(userOrders.stream().filter(o -> o.getMealType() == 1).count()));
            mealTypeDist.put("午餐", Math.toIntExact(userOrders.stream().filter(o -> o.getMealType() == 2).count()));
            mealTypeDist.put("晚餐", Math.toIntExact(userOrders.stream().filter(o -> o.getMealType() == 3).count()));
            dto.setMealTypeDistribution(mealTypeDist);

            preferences.add(dto);
        }

        return preferences;
    }

    private Map<String, Integer> buildMealTypeStats(List<OrderRecord> orders) {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("早餐", Math.toIntExact(orders.stream().filter(o -> o.getMealType() == 1).count()));
        stats.put("午餐", Math.toIntExact(orders.stream().filter(o -> o.getMealType() == 2).count()));
        stats.put("晚餐", Math.toIntExact(orders.stream().filter(o -> o.getMealType() == 3).count()));
        return stats;
    }

    private Map<String, Integer> buildCategoryStats(List<OrderItem> orderItems, Long familyId) {
        List<Dish> dishes = dishMapper.selectList(
                new LambdaQueryWrapper<Dish>().eq(Dish::getFamilyId, familyId)
        );
        Map<Long, String> dishCategoryMap = dishes.stream()
                .collect(Collectors.toMap(Dish::getId, Dish::getCategory, (a, b) -> a));

        Map<String, Integer> stats = new HashMap<>();
        orderItems.forEach(item -> {
            String category = dishCategoryMap.getOrDefault(item.getDishId(), "其他");
            stats.merge(category, item.getQuantity(), Integer::sum);
        });
        return stats;
    }

    private String getWeekDayName(DayOfWeek dayOfWeek) {
        String[] names = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        return names[dayOfWeek.getValue() - 1];
    }

    private List<OrderRecord> filterByMealType(List<OrderRecord> orders, int mealType) {
        return orders.stream()
                .filter(o -> o.getMealType() == mealType)
                .collect(Collectors.toList());
    }

    private List<String> getDistinctDishes(List<OrderRecord> orders, Map<Long, List<OrderItem>> itemsByOrderId) {
        Set<String> dishes = new HashSet<>();
        orders.forEach(o -> {
            List<OrderItem> items = itemsByOrderId.getOrDefault(o.getId(), new ArrayList<>());
            items.forEach(item -> dishes.add(item.getDishName()));
        });
        return new ArrayList<>(dishes);
    }
}
