package com.findit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateClaimRequest {

    @NotNull(message = "请选择招领信息")
    private Long foundItemId;

    private Long lostItemId;

    @NotBlank(message = "请填写认领说明")
    @Size(max = 1000, message = "认领说明不能超过 1000 个字符")
    private String statement;

    @NotBlank(message = "请填写所有权证明信息")
    @Size(max = 1500, message = "证明信息不能超过 1500 个字符")
    private String proof;
}
