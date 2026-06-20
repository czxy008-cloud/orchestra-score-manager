import request from './request'

export function listSections() {
  return request({
    url: '/sections',
    method: 'get'
  })
}

export function getSection(id) {
  return request({
    url: `/sections/${id}`,
    method: 'get'
  })
}

export function createSection(data) {
  return request({
    url: '/sections',
    method: 'post',
    data
  })
}

export function updateSection(data) {
  return request({
    url: '/sections',
    method: 'put',
    data
  })
}

export function deleteSection(id) {
  return request({
    url: `/sections/${id}`,
    method: 'delete'
  })
}
