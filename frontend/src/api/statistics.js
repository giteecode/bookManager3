import request from '@/utils/request'

export function getOverview() {
  return request({
    url: '/statistics/overview',
    method: 'get'
  })
}

export function getBorrowTrend(params) {
  return request({
    url: '/statistics/borrow-trend',
    method: 'get',
    params
  })
}

export function getHotBooks() {
  return request({
    url: '/statistics/hot-books',
    method: 'get'
  })
}

export function getActiveUsers() {
  return request({
    url: '/statistics/active-users',
    method: 'get'
  })
}

export function getCategoryDistribution() {
  return request({
    url: '/statistics/category-distribution',
    method: 'get'
  })
}

export function getInventoryStatistics() {
  return request({
    url: '/admin/statistics/inventory',
    method: 'get'
  })
}

export function getOverdueStatistics() {
  return request({
    url: '/admin/statistics/overdue',
    method: 'get'
  })
}

export function getDailyStatistics(params) {
  return request({
    url: '/admin/statistics/daily',
    method: 'get',
    params
  })
}

