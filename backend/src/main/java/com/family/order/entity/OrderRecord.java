package com.family.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("order_record")
public class OrderRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long familyId;
    private Long userId;
    private LocalDate mealDate;
    private Integer mealType; // 1-早餐，2-午餐，3-晚餐
    private Integer status; // 0-待确认，1-已确认，2-已完成
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private String userName;
}
