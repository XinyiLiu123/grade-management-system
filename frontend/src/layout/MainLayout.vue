<template>
  <el-container class="layout">
    <!-- 侧边菜单 -->
    <el-aside v-if="!isMobile" :width="collapsed ? '64px' : '220px'" class="sidebar">
      <div class="brand">
        <img src="/favicon.svg" alt="logo" class="brand-logo" />
        <span v-show="!collapsed" class="brand-text">成绩管理系统</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="collapsed"
        :collapse-transition="false"
        background-color="#16233c"
        text-color="#c3ccdd"
        active-text-color="#ffffff"
        router
        class="menu"
      >
        <template v-for="group in menus" :key="group.title">
          <el-sub-menu v-if="group.children.length > 1" :index="group.title">
            <template #title>
              <el-icon><component :is="group.icon" /></el-icon>
              <span>{{ group.title }}</span>
            </template>
            <el-menu-item v-for="item in group.children" :key="item.path" :index="item.path">
              {{ item.title }}
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="group.children[0].path">
            <el-icon><component :is="group.icon" /></el-icon>
            <template #title>{{ group.children[0].title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 移动端抽屉菜单 -->
    <el-drawer v-model="drawerVisible" direction="ltr" size="230px" :with-header="false" class="drawer">
      <div class="brand brand-drawer">
        <img src="/favicon.svg" alt="logo" class="brand-logo" />
        <span class="brand-text">成绩管理系统</span>
      </div>
      <el-menu :default-active="route.path" router background-color="#16233c" text-color="#c3ccdd"
               active-text-color="#ffffff" @select="drawerVisible = false">
        <el-menu-item v-for="item in flatMenus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-drawer>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button v-if="isMobile" text @click="drawerVisible = true">
            <el-icon :size="20"><Menu /></el-icon>
          </el-button>
          <el-button v-else text @click="collapsed = !collapsed">
            <el-icon :size="20"><Fold v-if="!collapsed" /><Expand v-else /></el-icon>
          </el-button>
          <div class="header-title">
            <span class="current-title">{{ route.meta.title }}</span>
            <span class="current-sub">{{ subtitle }}</span>
          </div>
        </div>
        <div class="header-right">
          <el-tag size="small" :type="roleTagType" effect="light" class="role-tag">{{ roleText }}</el-tag>
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="30" class="avatar">{{ avatarText }}</el-avatar>
              <span class="user-name">{{ userStore.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const collapsed = ref(false)
const drawerVisible = ref(false)
const isMobile = ref(false)

const menuConfig = {
  ADMIN: [
    { title: '教学运行', icon: 'DataBoard', children: [{ title: '数据看板', path: '/dashboard' }] },
    {
      title: '基础数据',
      icon: 'Files',
      children: [
        { title: '学院管理', path: '/base/colleges' },
        { title: '专业管理', path: '/base/majors' },
        { title: '班级管理', path: '/base/classes' },
        { title: '学生管理', path: '/base/students' },
        { title: '教师管理', path: '/base/teachers' },
        { title: '课程管理', path: '/base/courses' },
        { title: '学期管理', path: '/base/semesters' }
      ]
    },
    {
      title: '成绩管理',
      icon: 'Tickets',
      children: [
        { title: '开课管理', path: '/teaching/classes' },
        { title: '成绩审核', path: '/teaching/audit' },
        { title: '统计分析', path: '/stats' }
      ]
    }
  ],
  TEACHER: [
    { title: '教学首页', icon: 'HomeFilled', children: [{ title: '教学首页', path: '/teacher/home' }] },
    {
      title: '成绩管理',
      icon: 'EditPen',
      children: [
        { title: '成绩录入', path: '/teacher/scores' },
        { title: '成绩统计', path: '/teacher/stat' }
      ]
    }
  ],
  STUDENT: [
    { title: '我的成绩', icon: 'Document', children: [{ title: '我的成绩', path: '/student/scores' }] },
    { title: '成绩单', icon: 'Printer', children: [{ title: '成绩单', path: '/student/transcript' }] }
  ]
}

const menus = computed(() => menuConfig[userStore.role] || [])
const flatMenus = computed(() =>
  menus.value.flatMap((group) =>
    group.children.map((item) => ({ ...item, icon: group.icon }))
  )
)

const roleText = computed(() => ({ ADMIN: '教务管理员', TEACHER: '教师', STUDENT: '学生' }[userStore.role] || '访客'))
const roleTagType = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }[userStore.role] || 'info'))
const avatarText = computed(() => (userStore.realName || '?').slice(0, 1))
const subtitle = computed(() => userStore.user?.extraInfo || '')

function updateViewport() {
  isMobile.value = window.innerWidth < 992
  if (isMobile.value) collapsed.value = false
}

async function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  updateViewport()
  window.addEventListener('resize', updateViewport)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', updateViewport)
})
</script>

<style scoped>
.layout {
  height: 100vh;
}

.sidebar {
  background: #16233c;
  transition: width 0.2s;
  overflow-x: hidden;
}

.brand {
  height: 58px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  color: #fff;
  font-weight: 600;
  white-space: nowrap;
}

.brand-logo {
  width: 26px;
  height: 26px;
}

.brand-text {
  font-size: 15px;
  letter-spacing: 0.5px;
}

.brand-drawer {
  background: #16233c;
}

.menu {
  border-right: none;
}

.header {
  height: 58px;
  background: #fff;
  border-bottom: 1px solid var(--gms-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left,
.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.header-title {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.current-title {
  font-size: 15px;
  font-weight: 600;
}

.current-sub {
  font-size: 12px;
  color: var(--gms-muted);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}

.avatar {
  background: var(--gms-primary);
  font-size: 13px;
}

.user-name {
  font-size: 14px;
}

.main {
  padding: 18px;
  background: var(--gms-bg);
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .header {
    padding: 0 12px;
  }

  .main {
    padding: 12px;
  }

  .role-tag,
  .current-sub {
    display: none;
  }

  .user-name {
    display: none;
  }
}
</style>
