<template>
  <div class="h-full flex flex-col">
    <!-- 顶部操作栏 -->
    <div class="mb-4 flex items-center justify-between">
      <div class="flex items-center gap-3">
        <n-button v-permission="['SALES_TARGET:ADD']" type="primary" @click="handleAddClick">
          {{ t('salesTarget.new') }}
        </n-button>
        <n-select v-model:value="selectedPeriod" :options="periodOptions" class="w-[200px]" @update:value="handlePeriodChange" />
      </div>
      <div class="flex items-center gap-3">
        <n-statistic :label="t('salesTarget.totalProgress')">
          <n-number-animation :from="0" :to="totalProgress" :precision="2" suffix="%" />
        </n-statistic>
      </div>
    </div>

    <!-- 目标列表 -->
    <n-spin :show="loading">
      <div class="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
        <SalesTargetCard
          v-for="target in targetList"
          :key="target.id"
          :target="target"
          @edit="handleEdit"
          @delete="handleDelete"
          @view-progress="handleViewProgress"
        />
      </div>
    </n-spin>
  </div>

  <!-- 添加/编辑目标 -->
  <CrmModal v-model:show="showEditModal" :title="editModalTitle" @confirm="handleSave">
    <n-form ref="formRef" :model="formData" :rules="formRules" label-placement="left" label-width="140px">
      <n-form-item :label="t('salesTarget.targetType')" path="targetType">
        <n-select v-model:value="formData.targetType" :options="targetTypeOptions" @update:value="handleTargetTypeChange" />
      </n-form-item>
      <n-form-item :label="t('salesTarget.targetYear')" path="targetYear">
        <n-input-number v-model:value="formData.targetYear" :min="2020" :max="2030" class="w-full" />
      </n-form-item>
      <n-form-item v-if="formData.targetType === 'MONTH'" :label="t('salesTarget.targetMonth')" path="targetMonth">
        <n-input-number v-model:value="formData.targetMonth" :min="1" :max="12" class="w-full" />
      </n-form-item>
      <n-form-item v-if="formData.targetType === 'WEEK'" :label="t('salesTarget.targetWeek')" path="targetWeek">
        <n-input-number v-model:value="formData.targetWeek" :min="1" :max="52" class="w-full" />
      </n-form-item>
      <n-form-item :label="t('salesTarget.customerTarget')" path="customerTarget">
        <n-input-number v-model:value="formData.customerTarget" :min="0" class="w-full" />
      </n-form-item>
      <n-form-item :label="t('salesTarget.contractTarget')" path="contractTarget">
        <n-input-number v-model:value="formData.contractTarget" :min="0" class="w-full" />
      </n-form-item>
      <n-form-item :label="t('salesTarget.amountTarget')" path="amountTarget">
        <n-input-number v-model:value="formData.amountTarget" :min="0" :precision="2" class="w-full" />
      </n-form-item>
    </n-form>
  </CrmModal>

  <!-- 目标进度 -->
  <CrmDrawer v-model:show="showProgressDrawer" :title="t('salesTarget.progressDetail')" width="600px">
    <div v-if="progressData">
      <n-progress type="circle" :percentage="progressData.totalProgress || 0" class="mb-4" />
      <n-descriptions bordered :column="1">
        <n-descriptions-item :label="t('salesTarget.targetDescription')">
          {{ progressData.targetDescription }}
        </n-descriptions-item>
        <n-descriptions-item :label="t('salesTarget.customerProgress')">
          <n-progress :percentage="progressData.customerProgress || 0" />
          <span class="ml-2">{{ progressData.customerDetail }}</span>
        </n-descriptions-item>
        <n-descriptions-item :label="t('salesTarget.contractProgress')">
          <n-progress :percentage="progressData.contractProgress || 0" />
          <span class="ml-2">{{ progressData.contractDetail }}</span>
        </n-descriptions-item>
        <n-descriptions-item :label="t('salesTarget.amountProgress')">
          <n-progress :percentage="progressData.amountProgress || 0" />
          <span class="ml-2">{{ progressData.amountDetail }}</span>
        </n-descriptions-item>
      </n-descriptions>
    </div>
  </CrmDrawer>
</template>

<script setup lang="ts">
  import { NButton, NSelect, NInputNumber, NForm, NFormItem, NStatistic, NNumberAnimation, NSpin, NProgress, NDescriptions, NDescriptionsItem, useMessage } from 'naive-ui';
  import { useI18n } from '@lib/shared/hooks/useI18n';
  import type { SalesTargetItem, SaveSalesTargetParams, SalesTargetProgressItem } from '@lib/shared/models/salesTarget';
  import CrmModal from '@/components/pure/crm-modal/index.vue';
  import CrmDrawer from '@/components/pure/crm-drawer/index.vue';
  import SalesTargetCard from './salesTargetCard.vue';
  import { createSalesTarget, updateSalesTarget, deleteSalesTarget, getSalesTargetProgress, listSalesTargets } from '@/api/modules';

  const { t } = useI18n();
  const Message = useMessage();

  const loading = ref(false);
  const targetList = ref<SalesTargetItem[]>([]);
  const totalProgress = ref(0);

  // 周期选择
  const selectedPeriod = ref('ALL');
  const periodOptions = [
    { label: t('common.all'), value: 'ALL' },
    { label: t('salesTarget.periodYear'), value: 'YEAR' },
    { label: t('salesTarget.periodMonth'), value: 'MONTH' },
    { label: t('salesTarget.periodWeek'), value: 'WEEK' },
  ];

  // 目标类型
  const targetTypeOptions = [
    { label: t('salesTarget.typeYear'), value: 'YEAR' },
    { label: t('salesTarget.typeMonth'), value: 'MONTH' },
    { label: t('salesTarget.typeWeek'), value: 'WEEK' },
  ];

  // 编辑模态框
  const showEditModal = ref(false);
  const editModalTitle = computed(() => (formData.id ? t('common.edit') : t('salesTarget.new')));
  const formData = ref<SaveSalesTargetParams & { id?: string }>({
    userId: '',
    targetType: 'MONTH',
    targetYear: new Date().getFullYear(),
    targetMonth: new Date().getMonth() + 1,
    customerTarget: 0,
    contractTarget: 0,
    amountTarget: 0,
  });

  const formRules = {
    targetType: { required: true, message: t('salesTarget.targetTypeRequired'), trigger: 'change' },
    targetYear: { required: true, type: 'number', message: t('salesTarget.targetYearRequired'), trigger: 'change' },
    customerTarget: { required: true, type: 'number', message: t('salesTarget.customerTargetRequired'), trigger: 'change' },
    contractTarget: { required: true, type: 'number', message: t('salesTarget.contractTargetRequired'), trigger: 'change' },
    amountTarget: { required: true, type: 'number', message: t('salesTarget.amountTargetRequired'), trigger: 'change' },
  };

  // 进度抽屉
  const showProgressDrawer = ref(false);
  const progressData = ref<SalesTargetProgressItem | null>(null);

  // 加载目标列表
  async function loadTargets() {
    loading.value = true;
    try {
      const res = await listSalesTargets();
      targetList.value = res;
      // 计算总体进度
      if (res.length > 0) {
        totalProgress.value = res.reduce((sum, target) => {
          const progress = calculateTargetProgress(target);
          return sum + progress;
        }, 0) / res.length;
      }
    } catch (error) {
      Message.error(t('common.loadFailed'));
    } finally {
      loading.value = false;
    }
  }

  // 计算目标进度
  function calculateTargetProgress(target: SalesTargetItem): number {
    let count = 0;
    let total = 0;

    if (target.customerTarget && target.customerTarget > 0) {
      total += (target.customerCompleted || 0) / target.customerTarget * 100;
      count++;
    }
    if (target.contractTarget && target.contractTarget > 0) {
      total += (target.contractCompleted || 0) / target.contractTarget * 100;
      count++;
    }
    if (target.amountTarget && target.amountTarget > 0) {
      total += (target.amountCompleted || 0) / target.amountTarget * 100;
      count++;
    }

    return count > 0 ? total / count : 0;
  }

  function handleAddClick() {
    formData.value = {
      userId: '',
      targetType: 'MONTH',
      targetYear: new Date().getFullYear(),
      targetMonth: new Date().getMonth() + 1,
      customerTarget: 0,
      contractTarget: 0,
      amountTarget: 0,
    };
    showEditModal.value = true;
  }

  function handleEdit(target: SalesTargetItem) {
    formData.value = {
      id: target.id,
      userId: target.userId,
      targetType: target.targetType,
      targetYear: target.targetYear,
      targetMonth: target.targetMonth,
      targetWeek: target.targetWeek,
      customerTarget: target.customerTarget,
      contractTarget: target.contractTarget,
      amountTarget: target.amountTarget,
    };
    showEditModal.value = true;
  }

  async function handleSave() {
    try {
      if (formData.value.id) {
        await updateSalesTarget(formData.value);
        Message.success(t('common.updateSuccess'));
      } else {
        await createSalesTarget(formData.value);
        Message.success(t('common.addSuccess'));
      }
      showEditModal.value = false;
      loadTargets();
    } catch (error) {
      Message.error(t('common.operationFailed'));
    }
  }

  async function handleDelete(target: SalesTargetItem) {
    try {
      await deleteSalesTarget(target.id);
      Message.success(t('common.deleteSuccess'));
      loadTargets();
    } catch (error) {
      Message.error(t('common.deleteFailed'));
    }
  }

  async function handleViewProgress(target: SalesTargetItem) {
    try {
      const res = await getSalesTargetProgress(target.id);
      progressData.value = res;
      showProgressDrawer.value = true;
    } catch (error) {
      Message.error(t('common.loadFailed'));
    }
  }

  function handleTargetTypeChange() {
    // 重置月份/周
    formData.value.targetMonth = undefined;
    formData.value.targetWeek = undefined;
  }

  function handlePeriodChange() {
    loadTargets();
  }

  onMounted(() => {
    loadTargets();
  });
</script>
