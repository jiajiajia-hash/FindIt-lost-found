package com.findit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class FoundItemRequest {

    @NotBlank(message = "物品名称不能为空")
    @Size(max = 100, message = "物品名称不能超过 100 个字符")
    private String name;

    @NotNull(message = "请选择物品分类")
    private Long categoryId;

    @NotBlank(message = "请选择或填写物品颜色")
    @Size(max = 30, message = "颜色描述过长")
    private String color;

    @NotNull(message = "请选择拾获时间")
    @PastOrPresent(message = "拾获时间不能晚于当前时间")
    private LocalDateTime foundTime;

    @NotBlank(message = "拾获地点不能为空")
    @Size(max = 150, message = "拾获地点不能超过 150 个字符")
    private String foundLocation;

    @Size(max = 2000, message = "公开描述不能超过 2000 个字符")
    private String publicDescription;

    @Size(max = 1000, message = "公开特征不能超过 1000 个字符")
    private String publicFeatures;

    @NotBlank(message = "请填写私密验证特征，用于核验真正的失主")
    @Size(max = 1000, message = "私密验证特征不能超过 1000 个字符")
    private String privateFeatures;

    @NotBlank(message = "请填写联系方式")
    @Size(max = 100, message = "联系方式不能超过 100 个字符")
    private String contact;

    @Size(max = 4, message = "最多上传 4 张图片")
    private List<Long> imageIds;
}
