import type { BaseModel } from './common';

/**
 * 客服推单项
 */
export interface CustomerPushItem extends BaseModel {
  customerId: string;
  customerName: string;
  contractId: string;
  contractNumber: string;
  pushCount: number;
  pushAmount: number;
  dealCount: number;
  dealAmount: number;
  pushUser: string;
  pushTime: number;
  status: string;
  remark: string;
  organizationId: string;
}

/**
 * 保存客服推单参数
 */
export interface SaveCustomerPushParams {
  customerId: string;
  contractId?: string;
  pushCount: number;
  pushAmount: number;
  remark?: string;
}

/**
 * 更新客服推单参数
 */
export interface UpdateCustomerPushParams extends SaveCustomerPushParams {
  id: string;
}

/**
 * 客服推单统计
 */
export interface CustomerPushStatisticsItem {
  serviceUserId: string;
  serviceUserName: string;
  totalPushCount: number;
  totalPushAmount: number;
  totalDealCount: number;
  totalDealAmount: number;
  dealRate: number;
  period: string;
}
