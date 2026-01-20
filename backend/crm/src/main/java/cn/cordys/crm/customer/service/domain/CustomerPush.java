package cn.cordys.crm.customer.service.domain;

import cn.cordys.common.domain.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 客服推单
 *
 * @author jianxing
 * @date 2025-01-20
 */
@Data
@Table(name = "customer_push")
public class CustomerPush extends BaseModel {

    @Schema(description = "客户ID")
    private String customerId;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "合同ID")
    private String contractId;

    @Schema(description = "合同编号")
    private String contractNumber;

    @Schema(description = "推单数量")
    private Integer pushCount;

    @Schema(description = "推单金额")
    private BigDecimal pushAmount;

    @Schema(description = "成交数量")
    private Integer dealCount;

    @Schema(description = "成交金额")
    private BigDecimal dealAmount;

    @Schema(description = "推单人")
    private String pushUser;

    @Schema(description = "推单时间")
    private Long pushTime;

    @Schema(description = "推单状态")
    private String status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "组织ID")
    private String organizationId;
}
