package com.findit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ItemStatusRequest {

    @NotBlank(message = "物品状态不能为空")
    @Pattern(regexp = "ACTIVE|FOUND|RETURNED|CLOSED|PENDING_HANDOVER", message = "物品状态不合法")
    private String status;
}
