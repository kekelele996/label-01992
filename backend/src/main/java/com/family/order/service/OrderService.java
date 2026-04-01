package com.family.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.family.order.common.BusinessException;
import com.family.order.entity.Dish;
import com.family.order.entity.OrderItem;
import com.family.order.entity.OrderRecord;
import com.family.order.mapper.DishMapper;
import com.family.order.mapper.OrderItemMapper;
import com.family.order.mapper.OrderRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRecordMapper orderRecordMapper;
    private final OrderItemMapper orderItemMapper;
    private final DishMapper dishMapper;
    private final UserService userService;

    @Transactional
    public OrderRecord createOrder(Long familyId, Long userId, LocalDate mealDate,
                                   Integer mealType, List<Long> dishIds) {
        // 参数校验
        if (familyId == null || userId == null) {
            throw new BusinessException("家庭ID和用户ID不能为空");
        }
        if (mealDate == null) {
            throw new BusinessException("用餐日期不能为空");
        }
        if (mealType == null || mealType < 1 || mealType > 3) {
            throw new BusinessException("餐次无效，请选择早餐/午餐/晚餐");
        }
        if (dishIds == null || dishIds.isEmpty()) {
            throw new BusinessException("请至少选择一道菜品");
        }

        // 权限校验：用户必须属于该家庭
        userService.checkFamilyMember(userId, familyId);

        // 检查是否已有点餐记录
        OrderRecord existing = orderRecordMapper.selectOne(
                new LambdaQueryWrapper<OrderRecord>()
                        .eq(OrderRecord::getFamilyId, familyId)
                        .eq(OrderRecord::getUserId, userId)
                        .eq(OrderRecord::getMealDate, mealDate)
                        .eq(OrderRecord::getMealType, mealType)
        );

        if (existing != null) {
            orderItemMapper.delete(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, existing.getId())
            );
            addOrderItems(existing.getId(), dishIds);
            log.info("更新点餐: userId={}, familyId={}, mealDate={}, mealType={}, dishCount={}",
                    userId, familyId, mealDate, mealType, dishIds.size());
            return existing;
        }

        OrderRecord order = new OrderRecord();
        order.setFamilyId(familyId);
        order.setUserId(userId);
        order.setMealDate(mealDate);
        order.setMealType(mealType);
        order.setStatus(0);
        orderRecordMapper.insert(order);

        addOrderItems(order.getId(), dishIds);
        log.info("创建点餐: userId={}, familyId={}, orderId={}, mealDate={}, mealType={}, dishCount={}",
                userId, familyId, order.getId(), mealDate, mealType, dishIds.size());
        return order;
    }

    private void addOrderItems(Long orderId, List<Long> dishIds) {
        for (Long dishId : dishIds) {
            Dish dish = dishMapper.selectById(dishId);
            if (dish == null) {
                log.warn("点餐时菜品不存在，已跳过: dishId={}", dishId);
                continue;
            }
            OrderItem item = new OrderItem();
            item.setOrderId(orderId);
            item.setDishId(dishId);
            item.setDishName(dish.getName());
            item.setQuantity(1);
            orderItemMapper.insert(item);
        }
    }

    public List<OrderRecord> getByFamilyAndDate(Long familyId, LocalDate mealDate) {
        return orderRecordMapper.selectByFamilyAndDate(familyId, mealDate);
    }

    public void checkOrderFamilyMember(Long orderId, Long userId) {
        OrderRecord order = orderRecordMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        userService.checkFamilyMember(userId, order.getFamilyId());
    }

    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
        );
    }

    public Map<String, Object> getTodayOrders(Long familyId) {
        LocalDate today = LocalDate.now();
        List<OrderRecord> orders = getByFamilyAndDate(familyId, today);

        Map<String, Object> result = new HashMap<>();
        result.put("date", today);
        result.put("orders", orders);

        Map<String, List<OrderItem>> orderItems = new HashMap<>();
        for (OrderRecord order : orders) {
            List<OrderItem> items = getOrderItems(order.getId());
            orderItems.put(String.valueOf(order.getId()), items);
        }
        result.put("orderItems", orderItems);
        return result;
    }

    /** 更新订单状态 — 仅主人可操作 */
    public void updateStatus(Long orderId, Integer status, Long operatorId) {
        if (status == null || status < 0 || status > 2) {
            throw new BusinessException("无效的订单状态");
        }
        OrderRecord order = orderRecordMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        userService.checkOwner(operatorId, order.getFamilyId());

        order.setStatus(status);
        orderRecordMapper.updateById(order);
        log.info("更新订单状态: operatorId={}, orderId={}, status={}", operatorId, orderId, status);
    }
}
