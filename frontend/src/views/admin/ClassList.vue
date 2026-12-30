<template>
  <CrudPage
    title="班级管理"
    subtitle="维护行政班级，教学班与学生名单均以行政班为单位"
    :api="classApi"
    :columns="columns"
    :fields="fields"
    :search-fields="searchFields"
    :default-form="defaultForm"
    :rules="rules"
    add-text="新增班级"
  />
</template>

<script setup>
import { onMounted, ref } from 'vue'
import CrudPage from '@/components/CrudPage.vue'
import { classApi, majorApi } from '@/api'

const majorOptions = ref([])

const columns = [
  { prop: 'classNo', label: '班级编号', width: 120 },
  { prop: 'name', label: '班级名称', minWidth: 150 },
  { prop: 'majorName', label: '所属专业', minWidth: 180 },
  { prop: 'collegeName', label: '所属学院', minWidth: 150 },
  { prop: 'grade', label: '年级', width: 90, align: 'center' },
  { prop: 'counselor', label: '辅导员', width: 110 },
  { prop: 'studentCount', label: '学生数', width: 90, align: 'center' }
]

const fields = [
  { prop: 'majorId', label: '所属专业', type: 'select', span: 24, options: majorOptions },
  { prop: 'classNo', label: '班级编号', span: 12 },
  { prop: 'name', label: '班级名称', span: 12 },
  { prop: 'grade', label: '年级', type: 'number', span: 12, min: 2000, max: 2100 },
  { prop: 'counselor', label: '辅导员', span: 12 }
]

const searchFields = [
  { prop: 'keyword', label: '班级名称/编号', width: '220px' },
  { prop: 'majorId', label: '所属专业', type: 'select', options: majorOptions, width: '220px' }
]

const defaultForm = { majorId: null, classNo: '', name: '', grade: 2024, counselor: '' }

const rules = {
  majorId: [{ required: true, message: '请选择所属专业', trigger: 'change' }],
  classNo: [{ required: true, message: '请输入班级编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  grade: [{ required: true, message: '请输入年级', trigger: 'blur' }]
}

onMounted(async () => {
  const res = await majorApi.list()
  majorOptions.value = (res.data || []).map((item) => ({
    label: `${item.collegeName} / ${item.name}`,
    value: item.id
  }))
})
</script>
