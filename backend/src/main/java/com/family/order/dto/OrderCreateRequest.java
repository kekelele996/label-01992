package com.family.order.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class OrderCreateRequest {

    @NotNull(message = "家庭ID不能为空")
    private Long familyId;

    @NotNull(message = "用餐日期不能为空")
    private LocalDate mealDate;

    @NotNull(message = "餐次不能为空")
    @Min(value = 1, message = "餐次无效，请选择早餐/午餐/晚餐")
    @Max(value = 3, message = "餐次无效，请选择早餐/午餐/晚餐")
    private Integer mealType;

    @NotEmpty(message = "请至少选择一道菜品")
    private List<Long> dishIds;
}
