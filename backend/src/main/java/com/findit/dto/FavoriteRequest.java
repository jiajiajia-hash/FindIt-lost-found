package com.findit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class FavoriteRequest {

    @NotBlank(message = "物品类型不能为空")
    @Pattern(regexp = "LOST|FOUND", message = "物品类型不合法")
    private String itemType;

    @NotNull(message = "物品 ID 不能为空")
    private Long itemId;
}
