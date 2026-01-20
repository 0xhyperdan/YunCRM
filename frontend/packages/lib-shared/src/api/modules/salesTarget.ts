import type { CordysAxios } from '@lib/shared/api/http/Axios';

import {
  SalesTargetCreateUrl,
  SalesTargetUpdateUrl,
  SalesTargetDeleteUrl,
  SalesTargetProgressUrl,
  SalesTargetListUrl,
} from '@lib/shared/api/requrls/salesTarget';
import type {
  SalesTargetItem,
  SalesTargetProgressItem,
  SaveSalesTargetParams,
  UpdateSalesTargetParams,
} from '@lib/shared/models/salesTarget';

export default function useSalesTargetApi(CDR: CordysAxios) {
  // 创建销售目标
  function createSalesTarget(data: SaveSalesTargetParams) {
    return CDR.post({ url: SalesTargetCreateUrl, data });
  }

  // 更新销售目标
  function updateSalesTarget(data: UpdateSalesTargetParams) {
    return CDR.post({ url: SalesTargetUpdateUrl, data });
  }

  // 删除销售目标
  function deleteSalesTarget(id: string) {
    return CDR.post({ url: `${SalesTargetDeleteUrl}/${id}` });
  }

  // 获取目标进度
  function getSalesTargetProgress(targetId: string) {
    return CDR.get<SalesTargetProgressItem>({ url: `${SalesTargetProgressUrl}/${targetId}` });
  }

  // 查询用户目标列表
  function listSalesTargets() {
    return CDR.get<SalesTargetItem[]>({ url: SalesTargetListUrl });
  }

  return {
    createSalesTarget,
    updateSalesTarget,
    deleteSalesTarget,
    getSalesTargetProgress,
    listSalesTargets,
  };
}
