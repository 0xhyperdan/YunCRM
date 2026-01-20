<template>
  <CrmTable
    ref="crmTableRef"
    v-model:checked-row-keys="checkedRowKeys"
    v-bind="propsRes"
    class="crm-customer-push-table"
    :action-config="actionConfig"
    :fullscreen-target-ref="fullscreenTargetRef"
    @page-change="propsEvent.pageChange"
    @page-size-change="propsEvent.pageSizeChange"
    @sorter-change="propsEvent.sorterChange"
    @filter-change="propsEvent.filterChange"
    @batch-action="handleBatchAction"
    @refresh="searchData"
  >
    <template #actionLeft>
      <div class="flex items-center gap-[12px]">
        <n-button v-permission="['CUSTOMER_PUSH:ADD']" type="primary" @click="handleAddClick">
          {{ t('customerPush.new') }}
        </n-button>
        <n-button type="primary" ghost class="n-btn-outline-primary" @click="handleStatisticsClick">
          {{ t('customerPush.statistics') }}
        </n-button>
      </div>
    </template>
  </CrmTable>

  <!-- 添加/编辑推单 -->
  <CrmModal v-model:show="showEditModal" :title="editModalTitle" @confirm="handleSave">
    <n-form ref="formRef" :model="formData" :rules="formRules" label-placement="left" label-width="120px">
      <n-form-item :label="t('customerPush.customer')" path="customerId">
        <CrmCustomerSelect v-model:value="formData.customerId" />
      </n-form-item>
      <n-form-item :label="t('customerPush.pushCount')" path="pushCount">
        <n-input-number v-model:value="formData.pushCount" :min="1" class="w-full" />
      </n-form-item>
      <n-form-item :label="t('customerPush.pushAmount')" path="pushAmount">
        <n-input-number v-model:value="formData.pushAmount" :min="0" :precision="2" class="w-full" />
      </n-form-item>
      <n-form-item :label="t('common.remark')" path="remark">
        <n-input v-model:value="formData.remark" type="textarea" :rows="3" />
      </n-form-item>
    </n-form>
  </CrmModal>

  <!-- 标记成交 -->
  <CrmModal v-model:show="showDealModal" :title="t('customerPush.markAsDeal')" @confirm="handleMarkDeal">
    <n-form ref="dealFormRef" :model="dealData" :rules="dealRules" label-placement="left" label-width="120px">
      <n-form-item :label="t('customerPush.dealCount')" path="dealCount">
        <n-input-number v-model:value="dealData.dealCount" :min="1" class="w-full" />
      </n-form-item>
      <n-form-item :label="t('customerPush.dealAmount')" path="dealAmount">
        <n-input-number v-model:value="dealData.dealAmount" :min="0" :precision="2" class="w-full" />
      </n-form-item>
    </n-form>
  </CrmModal>

  <!-- 统计信息 -->
  <CrmModal v-model:show="showStatisticsModal" :title="t('customerPush.statistics')" :show-footer="false">
    <n-descriptions bordered :column="1">
      <n-descriptions-item :label="t('customerPush.totalPushCount')">
        {{ statistics.totalPushCount }}
      </n-descriptions-item>
      <n-descriptions-item :label="t('customerPush.totalPushAmount')">
        ¥{{ statistics.totalPushAmount }}
      </n-descriptions-item>
      <n-descriptions-item :label="t('customerPush.totalDealCount')">
        {{ statistics.totalDealCount }}
      </n-descriptions-item>
      <n-descriptions-item :label="t('customerPush.totalDealAmount')">
        ¥{{ statistics.totalDealAmount }}
      </n-descriptions-item>
      <n-descriptions-item :label="t('customerPush.dealRate')">
        {{ statistics.dealRate }}%
      </n-descriptions-item>
    </n-descriptions>
  </CrmModal>
</template>

<script setup lang="ts">
  import { DataTableRowKey, NButton, NForm, NFormItem, NInput, NInputNumber, NDescriptions, NDescriptionsItem, useMessage } from 'naive-ui';
  import { useI18n } from '@lib/shared/hooks/useI18n';
  import type { CustomerPushItem, SaveCustomerPushParams } from '@lib/shared/models/customerPush';
  import CrmTable from '@/components/pure/crm-table/index.vue';
  import { BatchActionConfig } from '@/components/pure/crm-table/type';
  import CrmModal from '@/components/pure/crm-modal/index.vue';
  import CrmCustomerSelect from '@/components/business/crm-user-select/index.vue';
  import { getCustomerPushList, addCustomerPush, updateCustomerPush, deleteCustomerPush, markAsDeal, getCustomerPushStatistics } from '@/api/modules';

  const props = defineProps<{
    fullscreenTargetRef?: HTMLElement | null;
  }>();

  const { t } = useI18n();
  const Message = useMessage();

  const checkedRowKeys = ref<DataTableRowKey[]>([]);
  const crmTableRef = ref();

  // 表格数据
  const { propsRes, propsEvent, searchData } = useFormCreateTable({
    tableName: 'customer_push',
    api: getCustomerPushList,
  });

  // 操作配置
  const actionConfig: BatchActionConfig = {
    baseAction: [
      {
        label: t('common.delete'),
        key: 'delete',
        permission: ['CUSTOMER_PUSH:DELETE'],
      },
    ],
  };

  // 编辑模态框
  const showEditModal = ref(false);
  const editModalTitle = computed(() => (formData.id ? t('common.edit') : t('customerPush.new')));
  const formData = ref<SaveCustomerPushParams & { id?: string }>({
    customerId: '',
    pushCount: 0,
    pushAmount: 0,
    remark: '',
  });

  const formRules = {
    customerId: { required: true, message: t('customerPush.customerRequired'), trigger: 'change' },
    pushCount: { required: true, type: 'number', message: t('customerPush.pushCountRequired'), trigger: 'change' },
    pushAmount: { required: true, type: 'number', message: t('customerPush.pushAmountRequired'), trigger: 'change' },
  };

  function handleAddClick() {
    formData.value = {
      customerId: '',
      pushCount: 0,
      pushAmount: 0,
      remark: '',
    };
    showEditModal.value = true;
  }

  async function handleSave() {
    try {
      if (formData.value.id) {
        await updateCustomerPush(formData.value);
        Message.success(t('common.updateSuccess'));
      } else {
        await addCustomerPush(formData.value);
        Message.success(t('common.addSuccess'));
      }
      showEditModal.value = false;
      searchData();
    } catch (error) {
      Message.error(t('common.operationFailed'));
    }
  }

  // 标记成交
  const showDealModal = ref(false);
  const dealData = ref({
    dealCount: 0,
    dealAmount: 0,
  });

  const dealRules = {
    dealCount: { required: true, type: 'number', message: t('customerPush.dealCountRequired'), trigger: 'change' },
    dealAmount: { required: true, type: 'number', message: t('customerPush.dealAmountRequired'), trigger: 'change' },
  };

  function handleBatchAction(key: string) {
    if (key === 'delete') {
      handleDelete();
    }
  }

  async function handleDelete() {
    try {
      await deleteCustomerPush(checkedRowKeys.value[0] as string);
      Message.success(t('common.deleteSuccess'));
      searchData();
    } catch (error) {
      Message.error(t('common.deleteFailed'));
    }
  }

  // 统计信息
  const showStatisticsModal = ref(false);
  const statistics = ref({
    totalPushCount: 0,
    totalPushAmount: 0,
    totalDealCount: 0,
    totalDealAmount: 0,
    dealRate: 0,
  });

  async function handleStatisticsClick() {
    try {
      const res = await getCustomerPushStatistics('MONTH');
      statistics.value = res;
      showStatisticsModal.value = true;
    } catch (error) {
      Message.error(t('common.loadFailed'));
    }
  }
</script>
