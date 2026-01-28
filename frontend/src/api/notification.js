import request from '@/utils/request'

export function reserveBook(bookId) {
  return request({
    url: '/reservations',
    method: 'post',
    params: { bookId },
  })
}

export function getMyNotifications(params) {
  return request({
    url: '/notification/my',
    method: 'get',
    params,
  })
}
// 添加标记通知为已读的功能接口
export function markNotificationAsRead(id) {
  return request({
    url: `/notification/markNotificationAsRead/${id}`,
    method: 'post',
  })
}

export function getAllReservations(params) {
  return request({
    url: '/admin/reservations',
    method: 'get',
    params,
  })
}

export function getReservationDetail(id) {
  return request({
    url: `/admin/reservations/${id}`,
    method: 'get',
  })
}
