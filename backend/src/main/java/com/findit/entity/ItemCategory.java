package com.findit.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("item_category")
public class ItemCategory extends BaseEntity {
    private String name;
    private String icon;
    private String color;
    private Integer sortOrder;
    private Integer status;

    @TableLogic
    private Integer deleted;
}
