package com.findit.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("report_record")
public class ReportRecord extends BaseEntity {
    private Long reporterId;
    private String itemType;
    private Long itemId;
    private String reason;
    private String description;
    private String status;
    private String handleNote;
    private Long handledBy;
    private LocalDateTime handledAt;
}
