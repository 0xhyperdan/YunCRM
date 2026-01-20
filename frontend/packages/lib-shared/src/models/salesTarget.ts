import type { BaseModel } from './common';

/**
 * 销售目标项
 */
export interface SalesTargetItem extends BaseModel {
  userId: string;
  userName: string;
  departmentId: string;
  targetType: 'YEAR' | 'MONTH' | 'WEEK';
  targetYear: number;
  targetMonth?: number;
  targetWeek?: number;
  customerTarget?: number;
  customerCompleted?: number;
  contractTarget?: number;
  contractCompleted?: number;
  amountTarget?: number;
  amountCompleted?: number;
  status: 'ACTIVE' | 'COMPLETED' | 'EXPIRED';
  organizationId: string;
}

/**
 * 保存销售目标参数
 */
export interface SaveSalesTargetParams {
  userId: string;
  targetType: 'YEAR' | 'MONTH' | 'WEEK';
  targetYear: number;
  targetMonth?: number;
  targetWeek?: number;
  customerTarget?: number;
  contractTarget?: number;
  amountTarget?: number;
}

/**
 * 更新销售目标参数
 */
export interface UpdateSalesTargetParams extends SaveSalesTargetParams {
  id: string;
}

/**
 * 销售目标进度
 */
export interface SalesTargetProgressItem {
  targetId: string;
  userId: string;
  userName: string;
  targetType: string;
  targetDescription: string;
  customerProgress?: number;
  contractProgress?: number;
  amountProgress?: number;
  totalProgress?: number;
  customerDetail?: string;
  contractDetail?: string;
  amountDetail?: string;
}
