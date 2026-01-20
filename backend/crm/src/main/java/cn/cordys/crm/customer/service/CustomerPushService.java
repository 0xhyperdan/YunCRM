package cn.cordys.crm.customer.service;

import cn.cordys.crm.customer.service.domain.CustomerPush;
import cn.cordys.crm.customer.service.domain.CustomerPushStatistics;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * 客服推单服务
 *
 * @author jianxing
 * @date 2025-01-20
 */
@Service
@Slf4j
@Tag(name = "客服推单管理")
public class CustomerPushService {

    @Resource
    private BaseMapper<CustomerPush> customerPushMapper;

    /**
     * 添加推单记录
     */
    @Transactional(rollbackFor = Exception.class)
    @Operation(summary = "添加推单记录")
    public CustomerPush add(CustomerPush customerPush, String userId) {
        customerPush.setPushUser(userId);
        customerPush.setPushTime(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        customerPush.setStatus("PENDING"); // 待成交状态
        customerPush.setDealCount(0);
        customerPush.setDealAmount(BigDecimal.ZERO);

        customerPushMapper.insert(customerPush);
        log.info("添加推单记录成功, customerId: {}, pushCount: {}", customerPush.getCustomerId(), customerPush.getPushCount());
        return customerPush;
    }

    /**
     * 更新推单记录
     */
    @Transactional(rollbackFor = Exception.class)
    @Operation(summary = "更新推单记录")
    public void update(CustomerPush customerPush, String userId) {
        customerPush.setUpdateUser(userId);
        customerPush.setUpdateTime(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());

        customerPushMapper.updateById(customerPush);
        log.info("更新推单记录成功, id: {}", customerPush.getId());
    }

    /**
     * 删除推单记录
     */
    @Transactional(rollbackFor = Exception.class)
    @Operation(summary = "删除推单记录")
    public void delete(String id, String userId) {
        customerPushMapper.deleteByPrimaryKey(id);
        log.info("删除推单记录成功, id: {}, operator: {}", id, userId);
    }

    /**
     * 标记为成交
     */
    @Transactional(rollbackFor = Exception.class)
    @Operation(summary = "标记推单为成交")
    public void markAsDeal(String id, Integer dealCount, BigDecimal dealAmount, String userId) {
        CustomerPush customerPush = customerPushMapper.selectByPrimaryKey(id);
        if (customerPush == null) {
            throw new RuntimeException("推单记录不存在");
        }

        customerPush.setDealCount(dealCount);
        customerPush.setDealAmount(dealAmount);
        customerPush.setStatus("DEAL");
        customerPush.setUpdateUser(userId);
        customerPush.setUpdateTime(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());

        customerPushMapper.updateById(customerPush);
        log.info("标记推单为成交成功, id: {}, dealCount: {}, dealAmount: {}", id, dealCount, dealAmount);
    }

    /**
     * 获取推单统计
     */
    @Operation(summary = "获取推单统计")
    public CustomerPushStatistics getStatistics(String orgId, String userId, String period) {
        // TODO: 根据period(月度/年度/本周)查询统计数据
        CustomerPushStatistics statistics = new CustomerPushStatistics();
        statistics.setServiceUserId(userId);

        // 计算成交率
        if (statistics.getTotalDealCount() != null && statistics.getTotalPushCount() != null
            && statistics.getTotalPushCount() > 0) {
            BigDecimal dealRate = BigDecimal.valueOf(statistics.getTotalDealCount())
                .divide(BigDecimal.valueOf(statistics.getTotalPushCount()), 2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
            statistics.setDealRate(dealRate);
        }

        return statistics;
    }

    /**
     * 分页查询推单记录
     */
    @Operation(summary = "分页查询推单记录")
    public Page<CustomerPush> page(String orgId, String userId, Integer pageNo, Integer pageSize) {
        Page<CustomerPush> page = new Page<>(pageNo, pageSize);

        // TODO: 添加查询条件和权限过滤
        customerPushMapper.selectPage(page, null);

        return page;
    }
}
