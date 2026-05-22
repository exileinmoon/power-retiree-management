import request from './request'

export const pageRules = (params) => request.get('/salary/rules', { params })

export const createRule = (data) => request.post('/salary/rules', data)

export const updateRule = (id, data) => request.put(`/salary/rules/${id}`, data)

export const deleteRule = (id) => request.delete(`/salary/rules/${id}`)

export const refreshRuleCache = () => request.post('/salary/rules/cache/refresh')

export const pageCalcs = (params) => request.get('/salary/calcs', { params })

export const requestCalc = (data) => request.post('/salary/calcs/request', data)

export const getCalcDetail = (id) => request.get(`/salary/calcs/${id}`)

export const updateCalc = (id, data) => request.put(`/salary/calcs/${id}`, data)

export const deleteCalc = (id) => request.delete(`/salary/calcs/${id}`)

export const exportCalcs = (params) => request.get('/salary/calcs/export', { params, responseType: 'blob' })
