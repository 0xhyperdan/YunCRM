<template>
  <n-card :title="target.userName || t('common.unknown')" class="h-full">
    <template #header-extra>
      <n-space>
        <n-button text @click="$emit('edit', target)">
          <template #icon>
            <n-icon><EditIcon /></n-icon>
          </template>
        </n-button>
        <n-popconfirm @positive-click="$emit('delete', target)">
          <template #trigger>
            <n-button text>
              <template #icon>
                <n-icon><DeleteIcon /></n-icon>
              </template>
            </n-button>
          </template>
          {{ t('common.deleteConfirm') }}
        </n-popconfirm>
      </n-space>
    </template>

    <n-space vertical :size="12">
      <div class="flex items-center justify-between">
        <span class="text-gray-500">{{ t('salesTarget.targetType') }}</span>
        <n-tag :type="getTargetTypeColor(target.targetType)">
          {{ getTargetTypeLabel(target.targetType) }}
        </n-tag>
      </div>

      <n-divider />

      <div v-if="target.customerTarget" class="flex items-center justify-between">
        <span class="text-gray-500">{{ t('salesTarget.customerTarget') }}</span>
        <span>{{ target.customerCompleted || 0 }} / {{ target.customerTarget }}</span>
      </div>

      <div v-if="target.contractTarget" class="flex items-center justify-between">
        <span class="text-gray-500">{{ t('salesTarget.contractTarget') }}</span>
        <span>{{ target.contractCompleted || 0 }} / {{ target.contractTarget }}</span>
      </div>

      <div v-if="target.amountTarget" class="flex items-center justify-between">
        <span class="text-gray-500">{{ t('salesTarget.amountTarget') }}</span>
        <span>¥{{ target.amountCompleted || 0 }} / ¥{{ target.amountTarget }}</span>
      </div>

      <n-button type="primary" ghost block @click="$emit('viewProgress', target)">
        {{ t('salesTarget.viewProgress') }}
      </n-button>
    </n-space>
  </n-card>
</template>

<script setup lang="ts">
  import { NCard, NSpace, NButton, NIcon, NTag, NPopconfirm, NDivider } from 'naive-ui';
  import { EditOutlined, DeleteOutlined } from '@vicons/antd';
  import { useI18n } from '@lib/shared/hooks/useI18n';
  import type { SalesTargetItem } from '@lib/shared/models/salesTarget';

  const props = defineProps<{
    target: SalesTargetItem;
  }>();

  const emit = defineEmits<{
    (e: 'edit', target: SalesTargetItem): void;
    (e: 'delete', target: SalesTargetItem): void;
    (e: 'viewProgress', target: SalesTargetItem): void;
  }>();

  const { t } = useI18n();

  const EditIcon = EditOutlined;
  const DeleteIcon = DeleteOutlined;

  function getTargetTypeColor(type: string) {
    const colors = {
      YEAR: 'success',
      MONTH: 'warning',
      WEEK: 'info',
    };
    return colors[type] || 'default';
  }

  function getTargetTypeLabel(type: string) {
    const labels = {
      YEAR: t('salesTarget.typeYear'),
      MONTH: t('salesTarget.typeMonth'),
      WEEK: t('salesTarget.typeWeek'),
    };
    return labels[type] || type;
  }
</script>
