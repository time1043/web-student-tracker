<script setup lang="ts">
defineProps<{
  lang?: 'en' | 'zh'
}>()

const whitelist = [
  { path: '/', desc: { en: 'Homepage (exact)', zh: '首页（精确匹配）' } },
  { path: '/auth', desc: { en: 'Auth pages', zh: '认证页面' } },
  { path: '/css/, /js/, /images/', desc: { en: 'Static resources', zh: '静态资源' } },
]

const publicList = [
  { path: '/teacher', cmd: 'LIST', desc: { en: 'View teacher list', zh: '查看教师列表' } },
  { path: '/course', cmd: 'LIST', desc: { en: 'View course list', zh: '查看课程列表' } },
]

const protectedRoutes = [
  { path: '/student', desc: { en: 'Full student CRUD', zh: '学生完整CRUD' } },
  { path: '/clazz', desc: { en: 'Full class CRUD', zh: '班级完整CRUD' } },
  { path: '/teacher (write)', desc: { en: 'ADD/UPDATE/DELETE', zh: '增删改操作' } },
  { path: '/course (write)', desc: { en: 'ADD/UPDATE/DELETE', zh: '增删改操作' } },
]
</script>

<template>
  <div class="access-control">
    <div class="section">
      <h4>Whitelist ({{ lang === 'zh' ? '公开' : 'Public' }})</h4>
      <div class="items">
        <span v-for="w in whitelist" :key="w.path" class="item public">
          <code>{{ w.path }}</code>
        </span>
      </div>
    </div>
    <div class="section">
      <h4>{{ lang === 'zh' ? '只读公开' : 'Read-only Public' }}</h4>
      <div class="items">
        <span v-for="p in publicList" :key="p.path" class="item readonly">
          <code>{{ p.path }}</code> → {{ p.cmd }}
        </span>
      </div>
    </div>
    <div class="section">
      <h4>{{ lang === 'zh' ? '需要登录' : 'Protected' }}</h4>
      <div class="items">
        <span v-for="r in protectedRoutes" :key="r.path" class="item protected">
          <code>{{ r.path }}</code>
        </span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.access-control {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}
.section h4 {
  margin: 0 0 0.4rem 0;
  font-size: 0.85em;
  color: #64748b;
}
.items {
  display: flex;
  flex-wrap: wrap;
  gap: 0.4rem;
}
.item {
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
  font-size: 0.8em;
}
.item.public { background: #dcfce7; color: #15803d; }
.item.readonly { background: #fef3c7; color: #b45309; }
.item.protected { background: #fee2e2; color: #dc2626; }
code {
  font-weight: 600;
}
</style>
