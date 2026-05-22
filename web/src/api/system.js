import request from './request'

export const login = (data) => request.post('/system/auth/login', data)

export const me = () => request.get('/system/auth/me')

export const pageUsers = (params) => request.get('/system/users', { params })

export const getUser = (id) => request.get(`/system/users/${id}`)

export const createUser = (data) => request.post('/system/users', data)

export const updateUser = (id, data) => request.put(`/system/users/${id}`, data)

export const deleteUser = (id) => request.delete(`/system/users/${id}`)

export const assignUserRoles = (id, ids) => request.put(`/system/users/${id}/roles`, { ids })

