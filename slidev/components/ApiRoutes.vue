<script setup lang="ts">
defineProps<{
  lang?: 'en' | 'zh'
}>()

const routes = {
  auth: [
    { method: 'GET', param: '-', desc: { en: 'Show login page', zh: '显示登录页' } },
    { method: 'GET', param: 'command=LOGOUT', desc: { en: 'Logout', zh: '退出登录' } },
    { method: 'POST', param: 'command=LOGIN', desc: { en: 'Process login', zh: '处理登录' } },
    { method: 'POST', param: 'command=REGISTER', desc: { en: 'Register user', zh: '注册用户' } },
  ],
  crud: [
    { method: 'GET', param: '-', desc: { en: 'List all', zh: '列表查询' } },
    { method: 'GET', param: 'command=LOAD&id=X', desc: { en: 'Load for update', zh: '加载编辑' } },
    { method: 'GET', param: 'command=DELETE&id=X', desc: { en: 'Delete', zh: '删除' } },
    { method: 'GET', param: 'command=DOWNLOAD', desc: { en: 'Download CSV', zh: '下载CSV' } },
    { method: 'POST', param: 'command=ADD', desc: { en: 'Add new', zh: '新增' } },
    { method: 'POST', param: 'command=UPDATE', desc: { en: 'Update', zh: '更新' } },
    { method: 'POST', param: 'command=UPLOAD', desc: { en: 'Upload CSV', zh: '上传CSV' } },
  ],
}
</script>

<template>
  <div class="routes-container">
    <table class="route-table">
      <thead>
        <tr>
          <th>Method</th>
          <th>Parameter</th>
          <th>{{ lang === 'zh' ? '描述' : 'Description' }}</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(r, i) in routes.crud" :key="i">
          <td><span :class="['method', r.method.toLowerCase()]">{{ r.method }}</span></td>
          <td><code>{{ r.param }}</code></td>
          <td>{{ lang === 'zh' ? r.desc.zh : r.desc.en }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.route-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.8em;
}
.route-table th,
.route-table td {
  padding: 0.4rem 0.6rem;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
}
.route-table th {
  background: #f3f4f6;
  font-weight: 600;
}
.method {
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
  font-weight: 600;
  font-size: 0.75em;
}
.method.get { background: #dbeafe; color: #1d4ed8; }
.method.post { background: #dcfce7; color: #15803d; }
code {
  font-size: 0.85em;
  background: #f3f4f6;
  padding: 0.1rem 0.3rem;
  border-radius: 3px;
}
</style>
