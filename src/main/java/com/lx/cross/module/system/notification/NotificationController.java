package com.lx.cross.module.system.notification;

import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.common.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 消息通知接口
 */
@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
@RequirePermission
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 获取当前用户未读通知数量
     */
    @GetMapping("/unread-count")
    public Result<Map<String, Object>> unreadCount() {
        Long userId = UserContext.getUserId();
        int count = notificationService.getUnreadCount(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("unreadCount", count);
        return Result.ok(result);
    }

    /**
     * 获取当前用户通知列表
     */
    @GetMapping("/list")
    public Result<List<NotificationService.Notification>> list(
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "true") boolean unreadOnly) {
        Long userId = UserContext.getUserId();
        List<NotificationService.Notification> notifications = notificationService.getUserNotifications(userId, 100);
        if (unreadOnly) {
            notifications.removeIf(n -> n.getRead() == 1);
        }
        if (notifications.size() > limit) {
            notifications = notifications.subList(0, limit);
        }
        return Result.ok(notifications);
    }

    /**
     * 标记指定通知为已读
     */
    @PostMapping("/read/{id}")
    public Result<?> markRead(@PathVariable Long id) {
        notificationService.markAsRead(UserContext.getUserId(), id);
        return Result.ok(null);
    }

    /**
     * 标记全部已读
     */
    @PostMapping("/read-all")
    public Result<?> markAllRead() {
        notificationService.markAllRead(UserContext.getUserId());
        return Result.ok(null);
    }

    /**
     * 手动发送测试通知（开发调试）
     */
    @PostMapping("/test")
    public Result<?> sendTest() {
        Long userId = UserContext.getUserId();
        notificationService.notifyContractApproved(
                System.currentTimeMillis(), userId, "测试合同-审批通过", 2, 2);
        return Result.ok("sent");
    }
}
