package com.lx.cross.module.system.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lx.cross.module.business.entity.BizContract;
import com.lx.cross.module.business.mapper.BizContractMapper;
import com.lx.cross.module.member.entity.UserMember;
import com.lx.cross.module.member.mapper.UserMemberMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 定时任务：会员到期提醒、合同到期提醒
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExpiryReminderScheduler {

    private final UserMemberMapper userMemberMapper;
    private final BizContractMapper contractMapper;

    /**
     * 每天上午9点检查会员到期情况
     * 提前7天、3天、当天发送提醒
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkMemberExpiry() {
        log.info("[Scheduler] 开始会员到期检查...");
        LocalDate today = LocalDate.now();
        List<Long> warnDays = java.util.Arrays.asList(0L, 3L, 7L);

        for (Long days : warnDays) {
            LocalDate targetDate = today.plusDays(days);
            LocalDateTime start = targetDate.atStartOfDay();
            LocalDateTime end = targetDate.plusDays(1).atStartOfDay();
            List<UserMember> list = userMemberMapper.selectList(
                    new LambdaQueryWrapper<UserMember>()
                            .eq(UserMember::getStatus, 1)
                            .ge(UserMember::getExpireTime, start)
                            .lt(UserMember::getExpireTime, end));
            if (!list.isEmpty()) {
                if (days == 0) {
                    log.warn("[Scheduler] 今日到期会员: {}人", list.size());
                } else {
                    log.warn("[Scheduler] {}天后到期会员: {}人", days, list.size());
                }
                for (UserMember m : list) {
                    long remaining = ChronoUnit.DAYS.between(today,
                            m.getExpireTime() != null ? m.getExpireTime().toLocalDate() : today);
                    log.info("[Scheduler] 会员到期提醒: userId={}, 剩余{}天, 过期时间={}",
                            m.getUserId(), remaining, m.getExpireTime());
                }
            }
        }
        log.info("[Scheduler] 会员到期检查完成");
    }

    /**
     * 每天上午10点检查合同到期情况
     * 提前30天、15天、7天发送提醒
     */
    @Scheduled(cron = "0 0 10 * * ?")
    public void checkContractExpiry() {
        log.info("[Scheduler] 开始合同到期检查...");
        LocalDate today = LocalDate.now();
        List<Long> warnDays = java.util.Arrays.asList(7L, 15L, 30L);

        for (Long days : warnDays) {
            LocalDate targetDate = today.plusDays(days);
            List<BizContract> list = contractMapper.selectList(
                    new LambdaQueryWrapper<BizContract>()
                            .eq(BizContract::getStatus, 1)
                            .ge(BizContract::getEndDate, targetDate)
                            .lt(BizContract::getEndDate, targetDate.plusDays(1)));
            if (!list.isEmpty()) {
                log.warn("[Scheduler] {}天后到期合同: {}条", days, list.size());
                for (BizContract c : list) {
                    long remaining = ChronoUnit.DAYS.between(today,
                            c.getEndDate() != null ? c.getEndDate() : today);
                    log.info("[Scheduler] 合同到期提醒: contractNo={}, 名称={}, 剩余{}天, 到期日期={}",
                            c.getContractNo(), c.getContractName(), remaining, c.getEndDate());
                }
            }
        }
        log.info("[Scheduler] 合同到期检查完成");
    }
}
