import request from './request'

/**
 * 获取授权列表
 */
export function getAuthorizationList(params) {
  return request({
    url: '/authorization/list',
    method: 'get',
    params
  })
}

/**
 * 获取授权详情
 */
export function getAuthorization(authType, id) {
  return request({
    url: `/authorization/${authType}/${id}`,
    method: 'get'
  })
}

/**
 * 创建授权
 */
export function createAuthorization(data) {
  return request({
    url: '/authorization',
    method: 'post',
    data
  })
}

/**
 * 更新授权
 */
export function updateAuthorization(authType, id, data) {
  return request({
    url: `/authorization/${authType}/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除授权
 */
export function deleteAuthorization(authType, id) {
  return request({
    url: `/authorization/${authType}/${id}`,
    method: 'delete'
  })
}

