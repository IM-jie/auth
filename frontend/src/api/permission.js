import request from './request'

/**
 * 权限判断
 */
export function checkAccess(data) {
  return request({
    url: '/permission/checkAccess',
    method: 'post',
    data
  })
}

/**
 * 获取授权资源列表
 */
export function getAuthorizedList(params) {
  return request({
    url: '/permission/getAuthorizedList',
    method: 'get',
    params
  })
}

/**
 * 获取数据权限范围
 */
export function getDataScope(params) {
  return request({
    url: '/permission/getDataScope',
    method: 'get',
    params
  })
}

