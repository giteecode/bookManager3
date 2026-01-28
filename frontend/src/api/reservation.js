import request from '@/utils/request'

export function reserveBook(bookId) {
  return request({
    url: '/reservations',
    method: 'post',
    params: { bookId }
  })
}

export function getMyReservations(params) {
  return request({
    url: '/reservations/my',
    method: 'get',
    params
  })
}

export function cancelReservation(id) {
  return request({
    url: `/reservations/${id}/cancel`,
    method: 'post'
  })
}

export function getAllReservations(params) {
  return request({
    url: '/admin/reservations',
    method: 'get',
    params
  })
}

export function getReservationDetail(id) {
  return request({
    url: `/admin/reservations/${id}`,
    method: 'get'
  })
}

