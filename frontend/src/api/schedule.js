import request from './request'

export function listSchedules(params) {
  return request({
    url: '/rehearsal-schedules',
    method: 'get',
    params
  })
}

export function getSchedule(id) {
  return request({
    url: `/rehearsal-schedules/${id}`,
    method: 'get'
  })
}

export function createSchedule(data) {
  return request({
    url: '/rehearsal-schedules',
    method: 'post',
    data
  })
}

export function updateSchedule(id, data) {
  return request({
    url: `/rehearsal-schedules/${id}`,
    method: 'put',
    data
  })
}

export function deleteSchedule(id) {
  return request({
    url: `/rehearsal-schedules/${id}`,
    method: 'delete'
  })
}

export function listSchedulesBySection(sectionId, params) {
  return request({
    url: `/rehearsal-schedules/section/${sectionId}`,
    method: 'get',
    params
  })
}

export function exportICal(id) {
  return request({
    url: `/rehearsal-schedules/${id}/export-ical`,
    method: 'get',
    responseType: 'blob'
  })
}

export function exportICalByRange(params) {
  return request({
    url: '/rehearsal-schedules/export-ical',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
