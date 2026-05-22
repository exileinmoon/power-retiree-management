import request from './request'

export const pageRetirees = (params) => request.get('/archive/retirees', { params })

export const getRetiree = (id) => request.get(`/archive/retirees/${id}`)

export const createRetiree = (data) => request.post('/archive/retirees', data)

export const updateRetiree = (id, data) => request.put(`/archive/retirees/${id}`, data)

export const archiveRetiree = (id, reason) => request.put(`/archive/retirees/${id}/archive`, { reason })

export const exportRetirees = (params) =>
  request.get('/archive/retirees/export', { params, responseType: 'blob' })

export const listFamilies = (retireeId) => request.get(`/archive/retirees/${retireeId}/families`)

export const addFamily = (retireeId, data) => request.post(`/archive/retirees/${retireeId}/families`, data)

export const updateFamily = (retireeId, familyId, data) =>
  request.put(`/archive/retirees/${retireeId}/families/${familyId}`, data)

export const deleteFamily = (retireeId, familyId) =>
  request.delete(`/archive/retirees/${retireeId}/families/${familyId}`)

