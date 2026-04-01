package com.family.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.family.order.entity.WishDish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface WishDishMapper extends BaseMapper<WishDish> {
    
    @Select("SELECT w.*, u.nickname as user_name FROM wish_dish w " +
            "LEFT JOIN user u ON w.user_id = u.id " +
            "WHERE w.family_id = #{familyId} " +
            "ORDER BY w.status, w.created_at DESC")
    List<WishDish> selectByFamilyWithUser(@Param("familyId") Long familyId);
}
