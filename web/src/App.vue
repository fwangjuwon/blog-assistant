<script setup lang="ts">
import { ref } from 'vue'

const result = ref('')

const checkHealth = async () => {
  result.value = 'calling...'
  try {
    const res = await fetch('/api/health')
    result.value = await res.text()
  } catch (e) {
    result.value = 'failed'
  }
}
</script>

<template>
  <div style="padding: 40px">
    <h1>Blog Assistant</h1>

    <button @click="checkHealth">API 연결 확인</button>

    <p style="margin-top: 12px">결과: {{ result }}</p>
  </div>
</template>
