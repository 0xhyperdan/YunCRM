<template>
  <div ref="customerPushRef" class="h-full">
    <CrmCard no-content-padding hide-footer>
      <div class="h-full px-[16px] pt-[16px]">
        <CustomerPushTable :fullscreen-target-ref="customerPushRef" />
      </div>
    </CrmCard>
  </div>
</template>

<script setup lang="ts">
  import CrmCard from '@/components/pure/crm-card/index.vue';
  import CustomerPushTable from './components/customerPushTable.vue';
</script>
