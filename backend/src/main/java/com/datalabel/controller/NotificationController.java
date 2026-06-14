package com.datalabel.controller;

import com.datalabel.common.Result;
import com.datalabel.dto.PageQueryDTO;
import com.datalabel.service.NotificationService;
import com.datalabel.vo.NotificationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public Result<Page<NotificationVO>> getMyNotifications(PageQueryDTO dto) {
        Page<NotificationVO> page = notificationService.getMyNotifications(dto);
        return Result.success(page);
    }

    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        Long count = notificationService.getUnreadCount();
        return Result.success(count);
    }

    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return Result.success();
    }

    @PutMapping("/read-all")
    public Result<Void> markAllAsRead() {
        notificationService.markAllAsRead();
        return Result.success();
    }
}
