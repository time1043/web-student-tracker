<script setup lang="ts">
defineProps<{
  path?: string
  port?: number
  height?: string
}>()
</script>

<template>
  <div class="app-demo-container">
    <iframe
      :src="`http://localhost:${port ?? 8080}${path ?? '/'}`"
      :style="{ height: height ?? '400px' }"
      class="app-demo-iframe"
      frameborder="0"
    />
  </div>
</template>

<style scoped>
.app-demo-container {
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1);
}
.app-demo-iframe {
  width: 100%;
  background: white;
}
</style>
