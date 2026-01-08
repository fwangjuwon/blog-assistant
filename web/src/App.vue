<script setup lang="ts">
import { ref } from 'vue'

const draftText = ref('')
const titleHint = ref('')
const loading = ref(false)

const title = ref('')
const plainText = ref('')
const html = ref('')

const generate = async () => {
  loading.value = true
  title.value = ''
  plainText.value = ''
  html.value = ''

  try {
    const res = await fetch('/api/v1/posts/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        draftText: draftText.value,
        titleHint: titleHint.value || null,
      }),
    })

    if (!res.ok) {
      const msg = await res.text()
      throw new Error(msg)
    }

    const data = await res.json()
    title.value = data.title
    plainText.value = data.plainText
    html.value = data.html
  } catch (e: any) {
    plainText.value = `에러: ${e?.message || 'unknown'}`
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div style="padding: 40px; max-width: 900px; margin: 0 auto">
    <h1>Blog Assistant (MVP)</h1>

    <div style="margin-top: 20px">
      <div style="margin-bottom: 8px">제목 힌트(선택)</div>
      <input v-model="titleHint" style="width: 100%; padding: 8px" placeholder="예: 신림 맛집 후기" />
    </div>

    <div style="margin-top: 16px">
      <div style="margin-bottom: 8px">초안</div>
      <textarea
        v-model="draftText"
        rows="8"
        style="width: 100%; padding: 8px"
        placeholder="네가 쓴 초안을 붙여넣기..."
      />
    </div>

    <button
      @click="generate"
      :disabled="loading || !draftText.trim()"
      style="margin-top: 12px; padding: 10px 14px"
    >
      {{ loading ? '생성 중...' : '글 생성 (MOCK)' }}
    </button>

    <hr style="margin: 24px 0" />

    <h2>결과</h2>
    <h3 style="margin-top: 12px">Title</h3>
    <div>{{ title }}</div>

    <h3 style="margin-top: 12px">Plain Text</h3>
   <pre style="background:#222; padding:12px; white-space:pre-wrap; color:#eee;">
  {{ plainText }}
</pre>

    <h3 style="margin-top: 12px">HTML Preview</h3>
    <div style="border: 1px solid #ddd; padding: 12px" v-html="html"></div>
  </div>
</template>
