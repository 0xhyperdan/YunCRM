package cn.cordys.crm.customer.service.controller;

import cn.cordys.common.annotationPermissionRequiresPermissions;
import cn.cordys.common.dto.Pager;
import cn.cordys.crm.customer.service.domain.CustomerPush;
import cn.cordys.crm.customer.service.domain.CustomerPushStatistics;
import cn.cordys.crm.customer.service.service.CustomerPushService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 客服推单控制器
 *
 * @author jianxing
 * @date 2025-01-20
 */
@RestController
@RequestMapping("/customerPush")
@Tag(name = "客服推单管理")
public class CustomerPushController {

    @Resource
    private CustomerPushService customerPushService;

    @PostMapping("/add")
    @Operation(summary = "添加推单记录")
    @RequiresPermissions("CUSTOMER_PUSH:ADD")
    public CustomerPush add(@RequestBody CustomerPush customerPush, HttpServletRequest request) {
        String userId = request.getAttribute("userId").toString();
        return customerPushService.add(customerPush, userId);
    }

    @PostMapping("/update")
    @Operation(summary = "更新推单记录")
    @RequiresPermissions("CUSTOMER_PUSH:UPDATE")
    public void update(@RequestBody CustomerPush customerPush, HttpServletRequest request) {
        String userId = request.getAttribute("userId").toString();
        customerPushService.update(customerPush, userId);
    }

    @PostMapping("/delete/{id}")
    @Operation(summary = "删除推单记录")
    @RequiresPermissions("CUSTOMER_PUSH:DELETE")
    public void delete(@PathVariable String id, HttpServletRequest request) {
        String userId = request.getAttribute("userId").toString();
        customerPushService.delete(id, userId);
    }

    @PostMapping("/markAsDeal/{id}")
    @Operation(summary = "标记推单为成交")
    @RequiresPermissions("CUSTOMER_PUSH:DEAL")
    public void markAsDeal(
        @PathVariable String id,
        @RequestParam Integer dealCount,
        @RequestParam BigDecimal dealAmount,
        HttpServletRequest request) {
        String userId = request.getAttribute("userId").toString();
        customerPushService.markAsDeal(id, dealCount, dealAmount, userId);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取推单统计")
    @RequiresPermissions("CUSTOMER_PUSH:READ")
    public CustomerPushStatistics getStatistics(
        @RequestParam String period,
        HttpServletRequest request) {
        String userId = request.getAttribute("userId").toString();
        String orgId = request.getAttribute("orgId").toString();
        return customerPushService.getStatistics(orgId, userId, period);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询推单记录")
    @RequiresPermissions("CUSTOMER_PUSH:READ")
    public Page<CustomerPush> page(
        @RequestParam(defaultValue = "1") Integer pageNo,
        @RequestParam(defaultValue = "10") Integer pageSize,
        HttpServletRequest request) {
        String userId = request.getAttribute("userId").toString();
        String orgId = request.getAttribute("orgId").toString();
        return customerPushService.page(orgId, userId, pageNo, pageSize);
    }
}
