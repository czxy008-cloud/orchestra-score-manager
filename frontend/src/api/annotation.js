import request from './request'

export function getGlobalAnnotations(params) {
  return request({
    url: '/annotations/global',
    method: 'get',
    params
  })
}

export function getMyAnnotations(params) {
  return request({
    url: '/annotations/my',
    method: 'get',
    params
  })
}

export function getAllVisibleAnnotations(params) {
  return request({
    url: '/annotations/all',
    method: 'get',
    params
  })
}

export function getAnnotationsByPage(params) {
  return request({
    url: '/annotations/page',
    method: 'get',
    params
  })
}

export function createAnnotation(data) {
  return request({
    url: '/annotations',
    method: 'post',
    data
  })
}

export function updateAnnotation(id, data) {
  return request({
    url: `/annotations/${id}`,
    method: 'put',
    data
  })
}

export function deleteAnnotation(id) {
  return request({
    url: `/annotations/${id}`,
    method: 'delete'
  })
}
