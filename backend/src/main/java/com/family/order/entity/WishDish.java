package com.family.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wish_dish")
public class WishDish {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long familyId;
    private Long userId;
    private String name;
    private String reason;
    private Integer status; // 0-待处理，1-已添加，2-已拒绝
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private String userName;
}
