package com.family.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.family.order.common.BusinessException;
import com.family.order.dto.StatisticsRequest;
import com.family.order.entity.OrderItem;
import com.family.order.entity.OrderRecord;
import com.family.order.mapper.OrderItemMapper;
import com.family.order.mapper.OrderRecordMapper;
import com.family.order.vo.DailyOrderVO;
import com.family.order.vo.DishRankVO;
import com.family.order.vo.StatisticsVO;
import com.family.order.vo.UserPreferenceVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    private static final Logger log = LoggerFactory.getLogger(StatisticsService.class);

    private final OrderRecordMapper orderRecordMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserService userService;

    public StatisticsService(OrderRecordMapper orderRecordMapper,
                             OrderItemMapper orderItemMapper,
                             UserService userService) {
        this.orderRecordMapper = orderRecordMapper;
        this.orderItemMapper = orderItemMapper;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public StatisticsVO getStatistics(StatisticsRequest request, Long currentUserId) {
        userService.checkOwner(currentUserId, request.getFamilyId());

        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();

        if (startDate == null || endDate == null) {
            throw new BusinessException("统计时间范围不能为空");
        }

        if (startDate.isAfter(endDate)) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }

        List<OrderRecord> orderRecords = orderRecordMapper.selectList(
                new LambdaQueryWrapper<OrderRecord>()
                        .eq(OrderRecord::getFamilyId, request.getFamilyId())
                        .between(OrderRecord::getMealDate, startDate, endDate)
        );

        List<Long> orderIds = orderRecords.stream()
                .map(OrderRecord::getId)
                .collect(Collectors.toList());

        List<OrderItem> allOrderItems = new ArrayList<>();
        if (!orderIds.isEmpty()) {
            allOrderItems = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>()
                            .in(OrderItem::getOrderId, orderIds)
            );
        }

        List<DishRankVO> dishRanking = orderRecordMapper.selectDishRanking(
                request.getFamilyId(), startDate, endDate
        );

        List<UserPreferenceVO> userPreferences = orderRecordMapper.selectUserPreferences(
                request.getFamilyId(), startDate, endDate
        );

        List<DailyOrderVO> dailyOrders = buildDailyOrders(orderRecords, allOrderItems, startDate, endDate);

        StatisticsVO vo = new StatisticsVO();
        vo.setTotalOrderCount(orderRecords.size());
        vo.setTotalDishCount(allOrderItems.size());
        vo.setTotalUserCount((int) orderRecords.stream()
                .map(OrderRecord::getUserId)
                .distinct()
                .count());
        vo.setDishRanking(dishRanking);
        vo.setUserPreferences(userPreferences);
        vo.setDailyOrders(dailyOrders);

        log.info("统计查询完成: familyId={}, startDate={}, endDate={}, orderCount={}",
                request.getFamilyId(), startDate, endDate, orderRecords.size());

        return vo;
    }

    private List<DailyOrderVO> buildDailyOrders(List<OrderRecord> orderRecords,
                                                List<OrderItem> allOrderItems,
                                                LocalDate startDate,
                                                LocalDate endDate) {
        Map<LocalDate, List<OrderRecord>> ordersByDate = orderRecords.stream()
                .collect(Collectors.groupingBy(OrderRecord::getMealDate));

        Map<Long, List<OrderItem>> itemsByOrderId = allOrderItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getOrderId));

        List<DailyOrderVO> result = new ArrayList<>();
        LocalDate current = startDate;

        while (!current.isAfter(endDate)) {
            List<OrderRecord> dayOrders = ordersByDate.getOrDefault(current, new ArrayList<>());

            List<String> allDishNames = new ArrayList<>();
            for (OrderRecord order : dayOrders) {
                List<OrderItem> items = itemsByOrderId.getOrDefault(order.getId(), new ArrayList<>());
                items.stream()
                        .map(OrderItem::getDishName)
                        .distinct()
                        .forEach(allDishNames::add);
            }

            DailyOrderVO vo = new DailyOrderVO();
            vo.setDate(current);
            vo.setTotalOrders(dayOrders.size());
            vo.setDishNames(allDishNames.stream().distinct().collect(Collectors.toList()));
            result.add(vo);

            current = current.plusDays(1);
        }

        return result;
    }
}
