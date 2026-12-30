<template>
  <div class="page">
    <el-row :gutter="16">
      <el-col :xs="24" :lg="14">
        <div class="page-card">
          <div class="page-header">
            <div>
              <h3 class="page-title">基本信息</h3>
              <div class="page-subtitle">账号信息由教务统一维护，如需变更请联系教务处</div>
            </div>
          </div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="登录账号">{{ user.username }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ user.realName }}</el-descriptions-item>
            <el-descriptions-item label="角色">{{ roleText }}</el-descriptions-item>
            <el-descriptions-item label="所属信息">{{ user.extraInfo }}</el-descriptions-item>
          </el-descriptions>
          <el-alert type="info" :closable="false" show-icon style="margin-top: 16px"
                    title="初始密码为 123456，首次登录后建议立即修改密码。" />
        </div>
      </el-col>

      <el-col :xs="24" :lg="10">
        <div class="page-card">
          <div class="page-header">
            <div>
              <h3 class="page-title">修改密码</h3>
              <div class="page-subtitle">新密码长度 6-20 位，修改后需重新登录</div>
            </div>
          </div>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="form.oldPassword" type="password" show-password placeholder="请输入原密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="form.newPassword" type="password" show-password placeholder="6-20 位" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="submit">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const submitting = ref(false)
const user = computed(() => userStore.user || {})

const roleText = computed(() => ({ ADMIN: '教务管理员', TEACHER: '任课教师', STUDENT: '学生' }[userStore.role] || '-'))

const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度需为 6-20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.newPassword) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    await authApi.changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    router.replace('/login')
  } finally {
    submitting.value = false
  }
}
</script>
