<template>
  <CrudPage
    title="学院管理"
    subtitle="维护学校二级学院（教学单位）基础信息"
    :api="collegeApi"
    :columns="columns"
    :fields="fields"
    :default-form="defaultForm"
    :rules="rules"
    add-text="新增学院"
  />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import { collegeApi } from '@/api'

const columns = [
  { prop: 'collegeNo', label: '学院编号', width: 130 },
  { prop: 'name', label: '学院名称', minWidth: 200 },
  { prop: 'dean', label: '院长', width: 110 },
  { prop: 'phone', label: '办公电话', width: 150 },
  { prop: 'majorCount', label: '下属专业数', width: 110, align: 'center' }
]

const fields = [
  { prop: 'collegeNo', label: '学院编号', span: 12, placeholder: '如 CIE' },
  { prop: 'name', label: '学院名称', span: 12 },
  { prop: 'dean', label: '院长', span: 12 },
  { prop: 'phone', label: '办公电话', span: 12 }
]

const defaultForm = { collegeNo: '', name: '', dean: '', phone: '' }

const rules = {
  collegeNo: [{ required: true, message: '请输入学院编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入学院名称', trigger: 'blur' }]
}
</script>
