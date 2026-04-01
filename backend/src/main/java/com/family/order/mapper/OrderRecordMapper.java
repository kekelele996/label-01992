package com.family.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.family.order.entity.OrderRecord;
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
}
