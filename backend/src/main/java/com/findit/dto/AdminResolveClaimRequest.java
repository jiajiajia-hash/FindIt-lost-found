package com.findit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminResolveClaimRequest {

    @NotBlank(message = "处理操作不能为空")
    @Pattern(regexp = "REJECT|CANCEL|COMPLETE", message = "处理操作不合法")
    private String action;

    @NotBlank(message = "请填写处理说明")
    @Size(max = 500, message = "处理说明不能超过 500 个字符")
    private String note;
}
