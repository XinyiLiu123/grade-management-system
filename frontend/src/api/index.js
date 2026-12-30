import request from './request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  me: () => request.get('/auth/me'),
  changePassword: (data) => request.put('/auth/password', data),
  logout: () => request.post('/auth/logout')
}

export const collegeApi = {
  list: (params) => request.get('/colleges', { params }),
  create: (data) => request.post('/colleges', data),
  update: (id, data) => request.put(`/colleges/${id}`, data),
  remove: (id) => request.delete(`/colleges/${id}`)
}

export const majorApi = {
  list: (params) => request.get('/majors', { params }),
  create: (data) => request.post('/majors', data),
  update: (id, data) => request.put(`/majors/${id}`, data),
  remove: (id) => request.delete(`/majors/${id}`)
}

export const classApi = {
  list: (params) => request.get('/classes', { params }),
  byMajor: (majorId) => request.get(`/classes/by-major/${majorId}`),
  create: (data) => request.post('/classes', data),
  update: (id, data) => request.put(`/classes/${id}`, data),
  remove: (id) => request.delete(`/classes/${id}`)
}

export const studentApi = {
  page: (params) => request.get('/students', { params }),
  detail: (id) => request.get(`/students/${id}`),
  create: (data) => request.post('/students', data),
  update: (id, data) => request.put(`/students/${id}`, data),
  remove: (id) => request.delete(`/students/${id}`),
  resetPassword: (id) => request.put(`/students/${id}/reset-password`)
}

export const teacherApi = {
  page: (params) => request.get('/teachers', { params }),
  all: () => request.get('/teachers/all'),
  detail: (id) => request.get(`/teachers/${id}`),
  create: (data) => request.post('/teachers', data),
  update: (id, data) => request.put(`/teachers/${id}`, data),
  remove: (id) => request.delete(`/teachers/${id}`),
  resetPassword: (id) => request.put(`/teachers/${id}/reset-password`)
}

export const courseApi = {
  page: (params) => request.get('/courses', { params }),
  all: () => request.get('/courses/all'),
  create: (data) => request.post('/courses', data),
  update: (id, data) => request.put(`/courses/${id}`, data),
  remove: (id) => request.delete(`/courses/${id}`)
}

export const semesterApi = {
  list: () => request.get('/semesters'),
  current: () => request.get('/semesters/current'),
  create: (data) => request.post('/semesters', data),
  update: (id, data) => request.put(`/semesters/${id}`, data),
  setCurrent: (id) => request.put(`/semesters/${id}/current`),
  remove: (id) => request.delete(`/semesters/${id}`)
}

export const teachingClassApi = {
  page: (params) => request.get('/teaching-classes', { params }),
  mine: (params) => request.get('/teaching-classes/mine', { params }),
  detail: (id) => request.get(`/teaching-classes/${id}`),
  create: (data) => request.post('/teaching-classes', data),
  update: (id, data) => request.put(`/teaching-classes/${id}`, data),
  changeStatus: (id, status) => request.put(`/teaching-classes/${id}/status`, null, { params: { status } }),
  remove: (id) => request.delete(`/teaching-classes/${id}`)
}

export const scoreApi = {
  byClass: (teachingClassId) => request.get('/scores', { params: { teachingClassId } }),
  my: (semesterId) => request.get('/scores/my', { params: { semesterId } }),
  saveBatch: (data) => request.post('/scores/batch', data),
  submit: (teachingClassId) => request.post(`/scores/submit/${teachingClassId}`),
  publish: (teachingClassId) => request.post(`/scores/publish/${teachingClassId}`),
  revoke: (teachingClassId) => request.post(`/scores/revoke/${teachingClassId}`),
  returnBack: (teachingClassId, remark) =>
    request.post(`/scores/return/${teachingClassId}`, null, { params: { remark } })
}

export const statApi = {
  dashboard: () => request.get('/stats/dashboard'),
  teachingClass: (id) => request.get(`/stats/teaching-class/${id}`),
  student: (id) => request.get(`/stats/student/${id}`),
  my: () => request.get('/stats/my'),
  teacher: () => request.get('/stats/teacher'),
  classRanking: (params) => request.get('/stats/class-ranking', { params })
}

export const exportApi = {
  teachingClass: (id) => request.get(`/export/teaching-class/${id}`, { responseType: 'blob' }),
  transcript: (studentId) => request.get(`/export/transcript/${studentId}`, { responseType: 'blob' })
}
