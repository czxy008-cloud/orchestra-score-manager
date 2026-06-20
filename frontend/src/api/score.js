import request from './request'

export function listScores(params) {
  return request({
    url: '/scores',
    method: 'get',
    params
  })
}

export function getScore(id) {
  return request({
    url: `/scores/${id}`,
    method: 'get'
  })
}

export function createScore(data) {
  return request({
    url: '/scores',
    method: 'post',
    data
  })
}

export function updateScore(id, data) {
  return request({
    url: `/scores/${id}`,
    method: 'put',
    data
  })
}

export function deleteScore(id) {
  return request({
    url: `/scores/${id}`,
    method: 'delete'
  })
}

export function getVersionTree(scoreId) {
  return request({
    url: `/score-versions/tree/${scoreId}`,
    method: 'get'
  })
}

export function createVersion(data) {
  return request({
    url: '/score-versions',
    method: 'post',
    data
  })
}

export function publishVersion(versionId) {
  return request({
    url: `/score-versions/${versionId}/publish`,
    method: 'post'
  })
}

export function getNextVersionNumber(params) {
  return request({
    url: '/score-versions/next-version-number',
    method: 'get',
    params
  })
}

export function compareVersions(params) {
  return request({
    url: '/score-versions/compare',
    method: 'post',
    params
  })
}

export function getVersion(versionId) {
  return request({
    url: `/score-versions/${versionId}`,
    method: 'get'
  })
}

export function deleteVersion(versionId) {
  return request({
    url: `/score-versions/${versionId}`,
    method: 'delete'
  })
}

export function getFilesByVersion(versionId) {
  return request({
    url: `/score-files/version/${versionId}`,
    method: 'get'
  })
}

export function getSectionFiles(versionId, sectionId) {
  return request({
    url: '/score-files/section',
    method: 'get',
    params: { versionId, sectionId }
  })
}

export function getFullScoreFile(versionId) {
  return request({
    url: `/score-files/full-score/${versionId}`,
    method: 'get'
  })
}

export function uploadScoreFile(data, onProgress) {
  const formData = new FormData()
  Object.keys(data).forEach(key => {
    if (key === 'file') {
      formData.append('file', data.file)
    } else if (data[key] != null) {
      formData.append(key, data[key])
    }
  })
  return request({
    url: '/score-files/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: onProgress
  })
}

export function deleteFile(fileId) {
  return request({
    url: `/score-files/${fileId}`,
    method: 'delete'
  })
}
