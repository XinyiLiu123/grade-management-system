<template>
  <CrudPage
    title="课程管理"
    subtitle="维护课程库信息，学分与课程性质将用于绩点与分类统计"
    :api="courseApi"
    :columns="columns"
    :fields="fields"
    :search-fields="searchFields"
    :default-form="defaultForm"
    :rules="rules"
    add-text="新增课程"
    form-width="620px"
  />
</template>

<script setup>
import { onMounted, ref } from 'vue'
import CrudPage from '@/components/CrudPage.vue'
import { collegeApi, courseApi } from '@/api'

const collegeOptions = ref([])
const typeOptions = [
  { label: '必修', value: '必修' },
  { label: '选修', value: '选修' },
  { label: '公选', value: '公选' }
]

const columns = [
  { prop: 'courseNo', label: '课程编号', width: 120 },
  { prop: 'name', label: '课程名称', minWidth: 190 },
  { prop: 'credit', label: '学分', width: 80, align: 'center' },
  { prop: 'hours', label: '学时', width: 80, align: 'center' },
  {
    prop: 'courseType',
    label: '课程性质',
    width: 100,
    align: 'center',
    type: 'tag',
    tagMap: {
      必修: { text: '必修', type: 'danger' },
      选修: { text: '选修', type: 'warning' },
      公选: { text: '公选', type: 'success' }
    }
  },
  { prop: 'collegeName', label: '开课学院', minWidth: 150 },
  { prop: 'description', label: '课程简介', minWidth: 220 }
]

const fields = [
  { prop: 'courseNo', label: '课程编号', span: 12 },
  { prop: 'name', label: '课程名称', span: 12 },
  { prop: 'credit', label: '学分', type: 'number', span: 12, min: 0.5, max: 10, step: 0.5, precision: 1 },
  { prop: 'hours', label: '学时', type: 'number', span: 12, min: 8, max: 200, step: 8 },
  { prop: 'courseType', label: '课程性质', type: 'select', span: 12, options: typeOptions },
  { prop: 'collegeId', label: '开课学院', type: 'select', span: 12, options: collegeOptions },
  { prop: 'description', label: '课程简介', type: 'textarea', span: 24, rows: 3 }
]

const searchFields = [
  { prop: 'keyword', label: '课程名称/编号', width: '220px' },
  { prop: 'collegeId', label: '开课学院', type: 'select', options: collegeOptions },
  { prop: 'courseType', label: '课程性质', type: 'select', options: typeOptions, width: '140px' }
]

const defaultForm = {
  courseNo: '',
  name: '',
  credit: 3,
  hours: 48,
  courseType: '必修',
  collegeId: null,
  description: ''
}

const rules = {
  courseNo: [{ required: true, message: '请输入课程编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  credit: [{ required: true, message: '请输入学分', trigger: 'blur' }],
  collegeId: [{ required: true, message: '请选择开课学院', trigger: 'change' }]
}

onMounted(async () => {
  const res = await collegeApi.list()
  collegeOptions.value = (res.data || []).map((item) => ({ label: item.name, value: item.id }))
})
</script>
