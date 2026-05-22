import request from './request'

export const pagePolicies = (params) => request.get('/ai/policies', { params })

export const createPolicy = (data) => request.post('/ai/policies', data)

export const updatePolicy = (id, data) => request.put(`/ai/policies/${id}`, data)

export const deletePolicy = (id) => request.delete(`/ai/policies/${id}`)

export const exportPolicies = (params) =>
  request.get('/ai/policies/export', { params, responseType: 'blob' })

export const ask = (question) => request.post('/ai/qa/ask', { question })

export const pageQaLogs = (params) => request.get('/ai/qa/logs', { params })

export const getQaLog = (id) => request.get(`/ai/qa/logs/${id}`)

export const updateQaLog = (id, data) => request.put(`/ai/qa/logs/${id}`, data)

export const deleteQaLog = (id) => request.delete(`/ai/qa/logs/${id}`)

export const assistantChat = (message) => request.post('/ai/assistant/chat', { message })

export const getAssistantConfig = () => request.get('/ai/assistant/config')

export const setAssistantApiKey = (apiKey) => request.post('/ai/assistant/config/api-key', { apiKey })

export const setAssistantModel = (model) => request.post('/ai/assistant/config/model', { model })
