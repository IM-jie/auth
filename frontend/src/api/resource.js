import request from './request'

/**
 * 获取资源列表
 */
export function getResourceList(params) {
  return request({
    url: '/resource/list',
    method: 'get',
    params
  })
}

/**
 * 获取资源详情
 */
export function getResource(id) {
  return request({
    url: `/resource/${id}`,
    method: 'get'
  })
}

/**
 * 创建资源
 */
export function createResource(data) {
  return request({
    url: '/resource',
    method: 'post',
    data
  })
}

/**
 * 更新资源
 */
export function updateResource(id, data) {
  return request({
    url: `/resource/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除资源
 */
export function deleteResource(id) {
  return request({
    url: `/resource/${id}`,
    method: 'delete'
  })
}

/**
 * 获取权限策略列表
 */
export function getPolicyList() {
  return request({
    url: '/resource/policies',
    method: 'get'
  })
}

/**
 * 获取资源授权详情
 */
export function getResourceAuthorization(resourceId) {
  return request({
    url: `/resource/${resourceId}/authorization`,
    method: 'get'
  })
}

/**
 * 保存资源授权
 */
export function saveAuthorization(data) {
  return request({
    url: '/resource/authorization',
    method: 'post',
    data
  })
}

