package cn.cordys.crm.customer.service.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 客服推单统计
 *
 * @author jianxing
 * @date 2025-01-20
 */
@Data
public class CustomerPushStatistics {

    @Schema(description = "客服ID")
    private String serviceUserId;

    @Schema(description = "客服姓名")
    private String serviceUserName;

    @Schema(description = "推单总数")
    private Integer totalPushCount;

    @Schema(description = "推单总金额")
    private BigDecimal totalPushAmount;

    @Schema(description = "成交总数")
    private Integer totalDealCount;

    @Schema(description = "成交总金额")
    private BigDecimal totalDealAmount;

    @Schema(description = "成交率")
    private BigDecimal dealRate;

    @Schema(description = "统计周期")
    private String period;
}
