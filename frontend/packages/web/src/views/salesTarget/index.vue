<template>
  <div ref="salesTargetRef" class="h-full">
    <CrmCard no-content-padding hide-footer>
      <div class="h-full px-[16px] pt-[16px]">
        <SalesTargetTable :fullscreen-target-ref="salesTargetRef" />
      </div>
    </CrmCard>
  </div>
</template>

<script setup lang="ts">
  import CrmCard from '@/components/pure/crm-card/index.vue';
  import SalesTargetTable from './components/salesTargetTable.vue';
</script>
