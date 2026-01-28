import request from '@/utils/request'

export function getBookComments(bookId, params) {
  return request({
    url: `/books/${bookId}/comments`,
    method: 'get',
    params
  })
}

export function addComment(bookId, data) {
  return request({
    url: `/books/${bookId}/comments`,
    method: 'post',
    data
  })
}

export function replyComment(id, data) {
  return request({
    url: `/comments/${id}/reply`,
    method: 'post',
    data
  })
}

export function deleteComment(id) {
  return request({
    url: `/comments/${id}`,
    method: 'delete'
  })
}

export function getAllComments(params) {
  return request({
    url: '/admin/comments',
    method: 'get',
    params
  })
}

