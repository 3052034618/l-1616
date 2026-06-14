package com.datalabel.vo;

import com.datalabel.enums.MessageTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationVO {

    private Long id;

    private MessageTypeEnum type;

    private String typeDesc;

    private String title;

    private String content;

    private Long relatedId;

    private Boolean isRead;

    private LocalDateTime readTime;

    private LocalDateTime createTime;
}
