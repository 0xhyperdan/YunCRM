import type { CordysAxios } from '@lib/shared/api/http/Axios';
import type { CommonList, TableQueryParams } from '@lib/shared/models/common';

import {
  CustomerPushPageUrl,
  CustomerPushAddUrl,
  CustomerPushUpdateUrl,
  CustomerPushDeleteUrl,
  CustomerPushMarkAsDealUrl,
  CustomerPushStatisticsUrl,
} from '@lib/shared/api/requrls/customerPush';
import type { CustomerPushItem, CustomerPushStatisticsItem, SaveCustomerPushParams, UpdateCustomerPushParams } from '@lib/shared/models/customerPush';

export default function useCustomerPushApi(CDR: CordysAxios) {
  // 获取客服推单列表
  function getCustomerPushList(data: TableQueryParams) {
    return CDR.post<CommonList<CustomerPushItem>>({ url: CustomerPushPageUrl, data });
  }

  // 添加客服推单
  function addCustomerPush(data: SaveCustomerPushParams) {
    return CDR.post({ url: CustomerPushAddUrl, data });
  }

  // 更新客服推单
  function updateCustomerPush(data: UpdateCustomerPushParams) {
    return CDR.post({ url: CustomerPushUpdateUrl, data });
  }

  // 删除客服推单
  function deleteCustomerPush(id: string) {
    return CDR.post({ url: `${CustomerPushDeleteUrl}/${id}` });
  }

  // 标记为成交
  function markAsDeal(id: string, dealCount: number, dealAmount: number) {
    return CDR.post({ url: `${CustomerPushMarkAsDealUrl}/${id}`, data: { dealCount, dealAmount } });
  }

  // 获取推单统计
  function getCustomerPushStatistics(period: string) {
    return CDR.get<CustomerPushStatisticsItem>({ url: CustomerPushStatisticsUrl, params: { period } });
  }

  return {
    getCustomerPushList,
    addCustomerPush,
    updateCustomerPush,
    deleteCustomerPush,
    markAsDeal,
    getCustomerPushStatistics,
  };
}
