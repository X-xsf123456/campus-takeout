<template>
  <el-tag :type="ORDER_STATUS_TYPE[status] || 'info'" effect="light" round size="small">
    {{ ORDER_STATUS[status] || '未知' }}
  </el-tag>
</template>

<script setup>
import { ORDER_STATUS, ORDER_STATUS_TYPE } from '@/utils/format'

defineProps({ status: { type: Number, default: 1 } })
</script>
