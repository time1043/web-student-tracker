<script setup lang="ts">
defineProps<{
  lang?: 'en' | 'zh'
}>()

const stack = [
  { layer: { en: 'Frontend', zh: '前端' }, tech: 'JSP, JSTL, HTML, CSS' },
  { layer: { en: 'Backend', zh: '后端' }, tech: 'Java Servlet' },
  { layer: { en: 'Database', zh: '数据库' }, tech: 'MySQL 8.0' },
  { layer: { en: 'Connection Pool', zh: '连接池' }, tech: 'Tomcat JDBC DataSource' },
  { layer: { en: 'Server', zh: '服务器' }, tech: 'Apache Tomcat 9.x' },
  { layer: { en: 'Build Tool', zh: '构建工具' }, tech: 'Maven' },
]
</script>

<template>
  <table class="tech-table">
    <thead>
      <tr>
        <th>{{ lang === 'zh' ? '层级' : 'Layer' }}</th>
        <th>{{ lang === 'zh' ? '技术' : 'Technology' }}</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="item in stack" :key="item.layer.en">
        <td>{{ lang === 'zh' ? item.layer.zh : item.layer.en }}</td>
        <td><code>{{ item.tech }}</code></td>
      </tr>
    </tbody>
  </table>
</template>

<style scoped>
.tech-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.9em;
}
.tech-table th,
.tech-table td {
  padding: 0.5rem 1rem;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
}
.tech-table th {
  background: #f3f4f6;
  font-weight: 600;
}
.tech-table code {
  background: #e5e7eb;
  padding: 0.1rem 0.3rem;
  border-radius: 4px;
  font-size: 0.85em;
}
</style>
