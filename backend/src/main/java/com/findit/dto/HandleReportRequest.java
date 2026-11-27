package com.findit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class HandleReportRequest {

    @NotBlank(message = "处理结果不能为空")
    @Pattern(regexp = "HANDLED|REJECTED", message = "处理结果不合法")
    private String status;

    @NotBlank(message = "请填写处理说明")
    @Size(max = 500, message = "处理说明不能超过 500 个字符")
    private String handleNote;
}
