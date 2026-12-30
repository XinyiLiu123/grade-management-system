<template>
  <div class="login-page">
    <div class="login-wrapper">
      <section class="intro">
        <div class="intro-top">
          <img src="/favicon.svg" alt="logo" class="logo" />
          <div class="school">
            <div class="school-name">江西理工大学</div>
            <div class="school-sub">工业软件学院 · Java Web 应用课程设计</div>
          </div>
        </div>
        <h1>大学成绩管理系统</h1>
        <p class="intro-desc">
          面向高校教务场景的一体化成绩管理平台，覆盖基础数据维护、开课排课、成绩录入、审核发布与学业分析全流程。
        </p>
        <ul class="feature-list">
          <li><el-icon><CircleCheck /></el-icon> 校—院—专业—班级四级组织结构管理</li>
          <li><el-icon><CircleCheck /></el-icon> 教师录入、教务审核、学生查询三级流程</li>
          <li><el-icon><CircleCheck /></el-icon> 绩点自动计算、成绩分布与班级排名分析</li>
          <li><el-icon><CircleCheck /></el-icon> 成绩表与个人成绩单 Excel 一键导出</li>
        </ul>
      </section>

      <section class="form-side">
        <div class="form-box">
          <h2>账号登录</h2>
          <p class="form-tip">请使用学号 / 工号 / 管理员账号登录</p>
          <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" clearable />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" show-password placeholder="请输入密码"
                        :prefix-icon="Lock" />
            </el-form-item>
            <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">登 录</el-button>
          </el-form>

          <div class="demo">
            <div class="demo-title">演示账号（初始密码均为 123456）</div>
            <div class="demo-list">
              <el-tag v-for="item in demoAccounts" :key="item.username" class="demo-tag" effect="plain"
                      @click="fill(item)">
                {{ item.label }}
              </el-tag>
            </div>
          </div>
        </div>
        <div class="copyright">© 2026 江西理工大学工业软件学院 · 大学成绩管理系统</div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { homeOf } from '@/router'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const demoAccounts = [
  { label: '管理员 admin', username: 'admin', password: '123456' },
  { label: '教师 T2016001', username: 'T2016001', password: '123456' },
  { label: '学生 202401201', username: '202401201', password: '123456' }
]

function fill(item) {
  form.username = item.username
  form.password = item.password
}

async function submit() {
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const data = await userStore.login({ username: form.username.trim(), password: form.password })
      ElMessage.success(`欢迎回来，${data.realName}`)
      const redirect = route.query.redirect
      router.push(redirect && redirect !== '/login' ? redirect : homeOf(data.role))
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 28px 16px;
  background: radial-gradient(circle at 12% 18%, #4a7cf7 0, #1b2f5c 46%, #0f1a30 100%);
  position: relative;
  overflow: hidden;
}

.login-page::before,
.login-page::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
}

.login-page::before {
  width: 420px;
  height: 420px;
  top: -140px;
  right: -80px;
}

.login-page::after {
  width: 320px;
  height: 320px;
  bottom: -120px;
  left: -80px;
}

.login-wrapper {
  width: 100%;
  max-width: 1040px;
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  background: rgba(255, 255, 255, 0.98);
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 24px 60px rgba(8, 18, 38, 0.35);
  position: relative;
  z-index: 1;
}

.intro {
  padding: 44px 40px;
  color: #fff;
  background: linear-gradient(150deg, #2f6fed 0%, #1b46b8 55%, #12306f 100%);
  display: flex;
  flex-direction: column;
}

.intro-top {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo {
  width: 40px;
  height: 40px;
  background: #fff;
  border-radius: 10px;
  padding: 2px;
}

.school-name {
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 1px;
}

.school-sub {
  font-size: 12px;
  opacity: 0.8;
  margin-top: 4px;
}

.intro h1 {
  font-size: 30px;
  margin: 40px 0 12px;
  letter-spacing: 2px;
}

.intro-desc {
  font-size: 13px;
  line-height: 1.9;
  opacity: 0.88;
  margin: 0;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin: 30px 0 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
  font-size: 13px;
}

.feature-list li {
  display: flex;
  align-items: center;
  gap: 8px;
  opacity: 0.95;
}

.form-side {
  padding: 46px 42px 30px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.form-box h2 {
  margin: 0;
  font-size: 22px;
  color: var(--gms-text);
}

.form-tip {
  color: var(--gms-muted);
  font-size: 13px;
  margin: 8px 0 26px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
  margin-top: 4px;
}

.demo {
  margin-top: 26px;
  padding-top: 18px;
  border-top: 1px dashed var(--gms-border);
}

.demo-title {
  font-size: 12px;
  color: var(--gms-muted);
  margin-bottom: 10px;
}

.demo-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.demo-tag {
  cursor: pointer;
}

.copyright {
  text-align: center;
  font-size: 12px;
  color: #9aa7bb;
  margin-top: 28px;
}

@media (max-width: 900px) {
  .login-wrapper {
    grid-template-columns: 1fr;
    max-width: 460px;
  }

  .intro {
    padding: 28px 26px 24px;
  }

  .intro h1 {
    font-size: 22px;
    margin: 22px 0 10px;
  }

  .feature-list {
    display: none;
  }

  .form-side {
    padding: 28px 26px 22px;
  }
}
</style>
