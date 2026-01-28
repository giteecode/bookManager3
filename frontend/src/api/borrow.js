import request from '@/utils/request'

export function borrowBook(data) {
  return request({
    url: '/borrows',
    method: 'post',
    data,
  })
}

export function getMyBorrows(params) {
  return request({
    url: '/borrows/my',
    method: 'get',
    params,
  })
}

export function returnBook(id) {
  return request({
    url: `/borrows/${id}/return`,
    method: 'post',
  })
}

export function getAllBorrows(params) {
  return request({
    url: '/admin/borrows',
    method: 'get',
    params,
  })
}

export function auditBorrow(id, data) {
  return request({
    url: `/admin/borrows/${id}/audit`,
    method: 'post',
    data,
  })
}

export function getOverdueBorrows(params) {
  return request({
    url: '/admin/borrows/overdue',
    method: 'get',
    params,
  })
}

export function getBorrowDetail(id) {
  return request({
    url: `/admin/borrows/${id}`,
    method: 'get',
  })
}

// 申请续借
export function requestRenew(data) {
  return request({
    url: `/borrows/renew`,
    method: 'post',
    data,
  })
}
