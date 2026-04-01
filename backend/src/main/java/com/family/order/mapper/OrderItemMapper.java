package com.family.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.family.order.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    @Select("SELECT oi.dish_name, COUNT(*) as count " +
            "FROM order_item oi " +
            "INNER JOIN order_record o ON oi.order_id = o.id " +
            "WHERE o.family_id = #{familyId} " +
            "AND o.meal_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY oi.dish_name " +
            "ORDER BY count DESC " +
            "LIMIT 10")
    List<Map<String, Object>> selectPopularDishes(@Param("familyId") Long familyId,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);

    @Select("SELECT o.meal_date, oi.dish_name, COUNT(*) as count " +
            "FROM order_item oi " +
            "INNER JOIN order_record o ON oi.order_id = o.id " +
            "WHERE o.family_id = #{familyId} " +
            "AND o.meal_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY o.meal_date, oi.dish_name " +
            "ORDER BY o.meal_date DESC, count DESC")
    List<Map<String, Object>> selectDailyDishes(@Param("familyId") Long familyId,
                                                 @Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);

    @Select("SELECT o.user_id, u.nickname as user_name, u.avatar, " +
            "COUNT(DISTINCT o.id) as order_count, " +
            "oi.dish_name, COUNT(oi.id) as dish_count " +
            "FROM order_record o " +
            "INNER JOIN order_item oi ON o.id = oi.order_id " +
            "INNER JOIN user u ON o.user_id = u.id " +
            "WHERE o.family_id = #{familyId} " +
            "AND o.meal_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY o.user_id, u.nickname, u.avatar, oi.dish_name " +
            "ORDER BY order_count DESC, dish_count DESC")
    List<Map<String, Object>> selectUserPreferences(@Param("familyId") Long familyId,
                                                     @Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate);
}
