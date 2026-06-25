package com.lx.cross.module.system.notification;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lx.cross.module.business.entity.BizContract;
import com.lx.cross.module.business.entity.BizContractApproval;
import com.lx.cross.module.business.mapper.BizContractApprovalMapper;
import com.lx.cross.module.business.mapper.BizContractMapper;
import com.lx.cross.module.member.entity.UserMember;
import com.lx.cross.module.member.mapper.UserMemberMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 消息通知服务
 * 负责：合同审批通知、会员到期提醒、业绩目标达成通知
 * 通知方式：站内信（可扩展短信/邮件/微信）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final BizContractMapper contractMapper;
    private final BizContractApprovalMapper approvalMapper;
    private final UserMemberMapper userMemberMapper;

    /** 内存通知队列（生产环境应使用Redis/消息队列） */
    private final ConcurrentHashMap<Long, List<Notification>> notificationStore = new ConcurrentHashMap<>();

    /**
     * 合同审批完成通知
     * 审批全部通过后通知合同创建人
     */
    @Async
    public void notifyContractApproved(Long contractId, Long userId, String contractName, int currentLevel, int approvalLevel) {
        BizContract contract = contractMapper.selectById(contractId);
        if (contract == null) return;

        String title;
        String content;
        int notifyType;

        if (currentLevel >= approvalLevel) {
            title = "合同审批全部通过";
            content = String.format("合同「%s」(编号:%s) 已完成全部%d级审批，请及时跟进签署。",
                    contract.getContractName(), contract.getContractNo(), approvalLevel);
            notifyType = 1;
        } else {
            title = "合同审批进度更新";
            content = String.format("合同「%s」已完成第%d级审批（共%d级），请等待上级审批。",
                    contract.getContractName(), currentLevel, approvalLevel);
            notifyType = 0;
        }

        Notification notif = new Notification();
        notif.setUserId(userId);
        notif.setTitle(title);
        notif.setContent(content);
        notif.setType(notifyType);
        notif.setBizType("CONTRACT");
        notif.setBizId(contractId);
        notif.setCreateTime(LocalDateTime.now());
        notif.setRead(0);
        notif.setId((long) (System.nanoTime() % 1000000));

        notificationStore.computeIfAbsent(userId, k -> new ArrayList<>()).add(notif);
        log.info("[通知] 合同审批通知: userId={}, title={}", userId, title);
    }

    /**
     * 合同审批驳回通知
     */
    @Async
    public void notifyContractRejected(Long contractId, Long userId, String contractName, String opinion) {
        Notification notif = new Notification();
        notif.setUserId(userId);
        notif.setTitle("合同审批被驳回");
        notif.setContent(String.format("合同「%s」审批被驳回，驳回意见: %s", contractName,
                opinion != null ? opinion : "无"));
        notif.setType(2);
        notif.setBizType("CONTRACT");
        notif.setBizId(contractId);
        notif.setCreateTime(LocalDateTime.now());
        notif.setRead(0);
        notif.setId((long) (System.nanoTime() % 1000000));

        notificationStore.computeIfAbsent(userId, k -> new ArrayList<>()).add(notif);
        log.warn("[通知] 合同驳回通知: userId={}, contractId={}", userId, contractId);
    }

    /**
     * 会员到期提醒通知
     * 到期前7天/3天/当天发送
     */
    @Async
    public void notifyMemberExpiry(Long userId, Long packageId, LocalDateTime expireTime, long remainingDays) {
        Notification notif = new Notification();
        notif.setUserId(userId);

        if (remainingDays <= 0) {
            notif.setTitle("会员已到期");
            notif.setContent(String.format("您的会员已于%s到期，部分功能将受限，请及时续费。", expireTime.toLocalDate()));
            notif.setType(2);
        } else if (remainingDays <= 3) {
            notif.setTitle("会员即将到期");
            notif.setContent(String.format("您的会员将于%d天后（%s）到期，请及时续费以免影响使用。",
                    remainingDays, expireTime.toLocalDate()));
            notif.setType(1);
        } else {
            notif.setTitle("会员到期提醒");
            notif.setContent(String.format("您的会员将于%d天后到期（%s），建议提前续费。",
                    remainingDays, expireTime.toLocalDate()));
            notif.setType(0);
        }

        notif.setBizType("MEMBER");
        notif.setBizId(packageId);
        notif.setCreateTime(LocalDateTime.now());
        notif.setRead(0);
        notif.setId((long) (System.nanoTime() % 1000000));

        notificationStore.computeIfAbsent(userId, k -> new ArrayList<>()).add(notif);
        log.info("[通知] 会员到期通知: userId={}, remainingDays={}", userId, remainingDays);
    }

    /**
     * 获取用户未读通知数量
     */
    public int getUnreadCount(Long userId) {
        List<Notification> list = notificationStore.get(userId);
        if (list == null) return 0;
        return (int) list.stream().filter(n -> n.getRead() == 0).count();
    }

    /**
     * 获取用户通知列表（按时间倒序）
     */
    public List<Notification> getUserNotifications(Long userId, int limit) {
        List<Notification> list = notificationStore.get(userId);
        if (list == null) return Collections.emptyList();
        return list.stream()
                .sorted(Comparator.comparing(Notification::getCreateTime).reversed())
                .limit(limit)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 标记通知为已读
     */
    public void markAsRead(Long userId, Long notificationId) {
        List<Notification> list = notificationStore.get(userId);
        if (list != null) {
            list.stream().filter(n -> n.getId().equals(notificationId)).forEach(n -> n.setRead(1));
        }
    }

    /**
     * 标记全部已读
     */
    public void markAllRead(Long userId) {
        List<Notification> list = notificationStore.get(userId);
        if (list != null) {
            list.forEach(n -> n.setRead(1));
        }
    }

    /**
     * 通知实体
     */
    @Data
    public static class Notification {
        private Long id;
        private Long userId;
        private String title;
        private String content;
        private Integer type;  // 0=信息, 1=警告, 2=重要
        private String bizType; // CONTRACT/MEMBER/PERFORMANCE
        private Long bizId;
        private Integer read;  // 0=未读, 1=已读
        private LocalDateTime createTime;
    }
}
