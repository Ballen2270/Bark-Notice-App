import request from './request'

export function listApiKeys() {
    return request({
        url: '/api-key/list',
        method: 'get'
    })
}

export function createApiKey(data) {
    return request({
        url: '/api-key/create',
        method: 'post',
        data
    })
}

export function updateApiKeyStatus(data) {
    return request({
        url: '/api-key/status',
        method: 'post',
        data
    })
}

export function deleteApiKey(id) {
    return request({
        url: `/api-key/${id}`,
        method: 'delete'
    })
}

export function listIpWhitelist() {
    return request({
        url: '/ip-whitelist/list',
        method: 'get'
    })
}

export function createIpWhitelist(data) {
    return request({
        url: '/ip-whitelist/create',
        method: 'post',
        data
    })
}

export function updateIpWhitelist(data) {
    return request({
        url: '/ip-whitelist/update',
        method: 'post',
        data
    })
}

export function deleteIpWhitelist(id) {
    return request({
        url: `/ip-whitelist/${id}`,
        method: 'delete'
    })
}
