package com.family.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FamilyJoinRequest {

    @NotBlank(message = "邀请码不能为空")
    private String inviteCode;
}
