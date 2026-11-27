package com.findit.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("operation_log")
public class OperationLog extends BaseEntity {
    private Long adminId;
    private String action;
    private String targetType;
    private Long targetId;
    private String detail;
    private String ip;
}
