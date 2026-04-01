package com.family.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.family.order.entity.OrderRecord;
import com.family.order.vo.DishRankVO;
import com.family.order.vo.UserPreferenceVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface OrderRecordMapper extends BaseMapper<OrderRecord> {
    
    @Select("SELECT o.*, u.nickname as user_name FROM order_record o " +
            "LEFT JOIN user u ON o.user_id = u.id " +
            "WHERE o.family_id = #{familyId} AND o.meal_date = #{mealDate} " +
            "ORDER BY o.meal_type, o.created_at")
    List<OrderRecord> selectByFamilyAndDate(@Param("familyId") Long familyId,
                                            @Param("mealDate") LocalDate mealDate);

    @Select("SELECT oi.dish_id, oi.dish_name, COUNT(*) as order_count FROM order_item oi " +
            "LEFT JOIN order_record o ON oi.order_id = o.id " +
            "WHERE o.family_id = #{familyId} AND o.meal_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY oi.dish_id, oi.dish_name " +
            "ORDER BY order_count DESC " +
            "LIMIT 10")
    List<DishRankVO> selectDishRanking(@Param("familyId") Long familyId,
                                       @Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);

    @Select("SELECT o.user_id, u.nickname as user_name, u.avatar, COUNT(*) as order_count, " +
            "(SELECT oi2.dish_name FROM order_item oi2 " +
            " LEFT JOIN order_record o2 ON oi2.order_id = o2.id " +
            " WHERE o2.user_id = o.user_id AND o2.family_id = #{familyId} " +
            " AND o2.meal_date BETWEEN #{startDate} AND #{endDate} " +
            " GROUP BY oi2.dish_name ORDER BY COUNT(*) DESC LIMIT 1) as favorite_dish " +
            "FROM order_record o " +
            "LEFT JOIN user u ON o.user_id = u.id " +
            "WHERE o.family_id = #{familyId} AND o.meal_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY o.user_id, u.nickname, u.avatar " +
            "ORDER BY order_count DESC")
    List<UserPreferenceVO> selectUserPreferences(@Param("familyId") Long familyId,
                                                 @Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);
}
