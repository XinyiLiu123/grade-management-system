<template>
  <CrudPage
    title="专业管理"
    subtitle="维护各学院下属专业，专业是班级与学生的归属依据"
    :api="majorApi"
    :columns="columns"
    :fields="fields"
    :search-fields="searchFields"
    :default-form="defaultForm"
    :rules="rules"
    add-text="新增专业"
  />
</template>

<script setup>
import { onMounted, ref } from 'vue'
import CrudPage from '@/components/CrudPage.vue'
import { collegeApi, majorApi } from '@/api'

const collegeOptions = ref([])

const columns = [
  { prop: 'majorNo', label: '专业编号', width: 120 },
  { prop: 'name', label: '专业名称', minWidth: 190 },
  { prop: 'collegeName', label: '所属学院', minWidth: 150 },
  { prop: 'degree', label: '授予学位', width: 120 },
  { prop: 'duration', label: '学制(年)', width: 90, align: 'center' },
  { prop: 'classCount', label: '班级数', width: 90, align: 'center' }
]

const fields = [
  { prop: 'collegeId', label: '所属学院', type: 'select', span: 12, options: collegeOptions },
  { prop: 'majorNo', label: '专业编号', span: 12 },
  { prop: 'name', label: '专业名称', span: 12 },
  { prop: 'degree', label: '授予学位', span: 12, placeholder: '如 工学学士' },
  { prop: 'duration', label: '学制(年)', type: 'number', span: 12, min: 2, max: 8 }
]

const searchFields = [
  { prop: 'keyword', label: '专业名称/编号', width: '220px' },
  { prop: 'collegeId', label: '所属学院', type: 'select', options: collegeOptions }
]

const defaultForm = { collegeId: null, majorNo: '', name: '', degree: '工学学士', duration: 4 }

const rules = {
  collegeId: [{ required: true, message: '请选择所属学院', trigger: 'change' }],
  majorNo: [{ required: true, message: '请输入专业编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入专业名称', trigger: 'blur' }]
}

onMounted(async () => {
  const res = await collegeApi.list()
  collegeOptions.value = (res.data || []).map((item) => ({ label: item.name, value: item.id }))
})
</script>
