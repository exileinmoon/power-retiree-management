import request from './request'

export const pageActivities = (params) => request.get('/activity/activities', { params })

export const createActivity = (data) => request.post('/activity/activities', data)

export const updateActivity = (id, data) => request.put(`/activity/activities/${id}`, data)

export const deleteActivity = (id) => request.delete(`/activity/activities/${id}`)

export const publishActivity = (id) => request.put(`/activity/activities/${id}/publish`)

export const exportActivities = (params) =>
  request.get('/activity/activities/export', { params, responseType: 'blob' })

export const pageSignups = (activityId, params) =>
  request.get(`/activity/activities/${activityId}/signups`, { params })

export const signup = (activityId, retireeId) =>
  request.post(`/activity/activities/${activityId}/signups`, { retireeId })

export const checkin = (activityId, retireeId) =>
  request.put(`/activity/activities/${activityId}/signups/checkin`, { retireeId })

export const cancelSignup = (activityId, retireeId) =>
  request.put(`/activity/activities/${activityId}/signups/cancel`, { retireeId })

export const updateSignup = (activityId, signupId, data) =>
  request.put(`/activity/activities/${activityId}/signups/${signupId}`, data)

export const deleteSignup = (activityId, signupId) =>
  request.delete(`/activity/activities/${activityId}/signups/${signupId}`)

export const exportSignups = (activityId, params) =>
  request.get(`/activity/activities/${activityId}/signups/export`, { params, responseType: 'blob' })
