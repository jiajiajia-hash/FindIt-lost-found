package com.findit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReviewClaimRequest {

    @NotBlank(message = "审核操作不能为空")
    @Pattern(regexp = "APPROVE|REJECT", message = "审核操作不合法")
    private String action;

    @Size(max = 500, message = "审核备注不能超过 500 个字符")
    private String note;
}
