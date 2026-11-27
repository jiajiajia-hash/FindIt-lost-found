package com.findit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateReportRequest {

    @NotBlank(message = "物品类型不能为空")
    @Pattern(regexp = "LOST|FOUND", message = "物品类型不合法")
    private String itemType;

    @NotNull(message = "物品 ID 不能为空")
    private Long itemId;

    @NotBlank(message = "请选择举报原因")
    @Size(max = 100, message = "举报原因过长")
    private String reason;

    @Size(max = 1000, message = "补充说明不能超过 1000 个字符")
    private String description;
}
