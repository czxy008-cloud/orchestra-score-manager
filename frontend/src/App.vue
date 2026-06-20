<template>
  <el-container class="layout-container">
    <el-header class="layout-header">
      <div class="header-left">
        <el-icon class="logo-icon" :size="28"><Music /></el-icon>
        <span class="app-title">交响乐团乐谱管理系统</span>
      </div>
      <div class="header-center">
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          router
          background-color="transparent"
          text-color="#fff"
          active-text-color="#ffd04b"
        >
          <el-menu-item index="/scores">
            <el-icon><Document /></el-icon>
            <span>乐谱管理</span>
          </el-menu-item>
          <el-menu-item index="/schedules">
            <el-icon><Calendar /></el-icon>
            <span>排练日程</span>
          </el-menu-item>
          <el-menu-item index="/viewer">
            <el-icon><Reading /></el-icon>
            <span>乐谱阅览</span>
          </el-menu-item>
        </el-menu>
      </div>
      <div class="header-right">
        <el-dropdown>
          <span class="user-info">
            <el-avatar :size="32" :icon="UserFilled" />
            <span class="user-name">{{ currentUser.realName }}</span>
            <el-tag size="small" :type="userRoleTagType">{{ userRoleText }}</el-tag>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>个人设置</el-dropdown-item>
              <el-dropdown-item divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-main class="layout-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { UserFilled } from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()

const currentUser = computed(() => userStore.user)
const activeMenu = computed(() => route.path)
const userRoleText = computed(() => {
  const map = { CONDUCTOR: '指挥', ADMIN: '管理员', MUSICIAN: '乐手' }
  return map[currentUser.value.role] || '未知'
})
const userRoleTagType = computed(() => {
  const map = { CONDUCTOR: 'danger', ADMIN: 'warning', MUSICIAN: 'primary' }
  return map[currentUser.value.role] || 'info'
})
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.layout-header {
  background: linear-gradient(135deg, #1a237e 0%, #283593 100%);
  display: flex;
  align-items: center;
  padding: 0 24px;
  color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  flex-shrink: 0;
  height: 64px;

  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;
    width: 280px;

    .logo-icon {
      color: #ffd04b;
    }

    .app-title {
      font-size: 20px;
      font-weight: 600;
      letter-spacing: 1px;
    }
  }

  .header-center {
    flex: 1;
    display: flex;
    justify-content: center;

    :deep(.el-menu) {
      border-bottom: none;
    }

    :deep(.el-menu-item) {
      height: 64px;
      line-height: 64px;
    }
  }

  .header-right {
    width: 280px;
    display: flex;
    justify-content: flex-end;

    .user-info {
      display: flex;
      align-items: center;
      gap: 10px;
      cursor: pointer;

      .user-name {
        font-size: 14px;
      }
    }
  }
}

.layout-main {
  flex: 1;
  padding: 20px;
  background: #f0f2f5;
  overflow: auto;
}

@media (max-width: 768px) {
  .layout-header {
    padding: 0 12px;
    .header-left {
      width: auto;
      .app-title {
        font-size: 16px;
      }
    }
    .header-center {
      :deep(.el-menu-item) {
        padding: 0 10px;
        font-size: 13px;
      }
    }
    .header-right {
      width: auto;
      .user-name {
        display: none;
      }
    }
  }
}
</style>
