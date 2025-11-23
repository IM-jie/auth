<template>
  <el-menu
    :default-active="activeMenu"
    class="sidebar-menu"
    :collapse="isCollapse"
    router
  >
    <el-menu-item index="/resource/list">
      <el-icon><Document /></el-icon>
      <template #title>资源管理</template>
    </el-menu-item>
    <el-menu-item index="/authorization/list">
      <el-icon><Lock /></el-icon>
      <template #title>授权管理</template>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'
import { Document, Lock } from '@element-plus/icons-vue'

const route = useRoute()
const isCollapse = ref(false)

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/resource')) {
    return '/resource/list'
  } else if (path.startsWith('/authorization')) {
    return '/authorization/list'
  }
  return '/resource/list'
})
</script>

<style scoped>
.sidebar-menu {
  height: 100%;
  border-right: none;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 200px;
}
</style>

