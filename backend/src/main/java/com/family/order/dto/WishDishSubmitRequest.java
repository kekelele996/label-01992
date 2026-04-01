package com.family.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WishDishSubmitRequest {

    @NotNull(message = "家庭ID不能为空")
    private Long familyId;

    @NotBlank(message = "菜品名称不能为空")
    private String name;

    private String reason;
}
