package cn.cordys.crm.contract.job;

import cn.cordys.common.util.JSON;
import cn.cordys.crm.contract.domain.Contract;
import cn.cordys.crm.contract.mapper.ExtContractMapper;
import cn.cordys.crm.system.notice.SendNotice;
import cn.cordys.crm.system.notice.common.NoticeModel;
import cn.cordys.quartz.anno.QuartzScheduled;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 合同到期提醒定时任务
 * 提醒时间: 到期前1个月、半个月、1周、3天
 *
 * @author jianxing
 * @date 2025-01-20
 */
@Component
@Slf4j
public class ContractExpiryReminderJob {

    @Resource
    private ExtContractMapper extContractMapper;

    /**
     * 每天早上9点执行合同到期提醒检查
     */
    @QuartzScheduled(cron = "0 0 9 * * ?")
    public void checkContractExpiry() {
        try {
            log.info("开始执行合同到期提醒检查");
            // 检查不同时间段的到期提醒
            checkAndSendReminders();
        } catch (Exception e) {
            log.error("合同到期提醒检查异常: ", e);
        }
    }

    /**
     * 检查并发送提醒
     */
    private void checkAndSendReminders() {
        long today = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();

        // 定义提醒时间点(天数)
        Map<String, Long> reminderPeriods = new HashMap<>();
        reminderPeriods.put("one_month", 30L);      // 1个月
        reminderPeriods.put("half_month", 15L);    // 半个月
        reminderPeriods.put("one_week", 7L);       // 1周
        reminderPeriods.put("three_days", 3L);     // 3天

        for (Map.Entry<String, Long> entry : reminderPeriods.entrySet()) {
            String period = entry.getKey();
            Long days = entry.getValue();
            long targetDate = today + (days * 24 * 60 * 60 * 1000);

            // 查询到期的合同
            List<Contract> expiringContracts = extContractMapper.selectExpiringContracts(
                targetDate,
                targetDate + (24 * 60 * 60 * 1000) // 当天范围内
            );

            if (CollectionUtils.isNotEmpty(expiringContracts)) {
                log.info("找到{}份合同将在{}天后到期", expiringContracts.size(), days);
                sendReminders(expiringContracts, period, days);
            }
        }
    }

    /**
     * 发送提醒通知
     */
    @SendNotice(
        title = "合同到期提醒",
        content = "您负责的合同即将到期,请及时跟进!",
        linkName = "查看合同",
        linkModule = "CONTRACT",
        linkPage = "contractDetail"
    )
    private void sendReminders(List<Contract> contracts, String period, Long days) {
        List<NoticeModel> noticeModels = new ArrayList<>();

        for (Contract contract : contracts) {
            NoticeModel noticeModel = new NoticeModel();
            noticeModel.setReceiveUserIds(JSON.toJSONString(List.of(contract.getOwner())));

            // 构建通知内容
            String content = String.format(
                "您负责的合同【%s】将在%d天后到期(到期日期: %s),请及时跟进续签事宜!",
                contract.getName(),
                days,
                formatDate(contract.getEndTime())
            );

            Map<String, Object> data = new HashMap<>();
            data.put("contractId", contract.getId());
            data.put("contractName", contract.getName());
            data.put("days", days);
            data.put("endTime", contract.getEndTime());
            data.put("period", period);
            data.put("amount", contract.getAmount());

            noticeModel.setContent(content);
            noticeModel.setData(data);
            noticeModels.add(noticeModel);
        }

        // 通知会通过@SendNotice注解自动发送
        log.info("已发送{}条合同到期提醒通知", noticeModels.size());
    }

    /**
     * 格式化日期
     */
    private String formatDate(Long timestamp) {
        if (timestamp == null) {
            return "未设置";
        }
        LocalDate date = LocalDate.ofEpochDay(timestamp / (24 * 60 * 60 * 1000));
        return date.toString();
    }
}
