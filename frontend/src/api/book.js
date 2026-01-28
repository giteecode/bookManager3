import request from '@/utils/request'

export function getBookList(params) {
  return request({
    url: '/books',
    method: 'get',
    params,
  })
}

export function getBookDetail(id) {
  return request({
    url: `/books/${id}`,
    method: 'get',
  })
}

export function searchBooks(params) {
  return request({
    url: '/books/search',
    method: 'get',
    params,
  })
}

export function addBook(data) {
  return request({
    url: '/admin/books',
    method: 'post',
    data,
  })
}

export function updateBook(id, data) {
  return request({
    url: `/admin/books/${id}`,
    method: 'put',
    data,
  })
}

export function deleteBook(id) {
  return request({
    url: `/admin/books/${id}`,
    method: 'delete',
  })
}

export function updateBookStatus(id, status) {
  return request({
    url: `/admin/books/${id}/status`,
    method: 'put',
    params: { status },
  })
}

export function uploadCover(id, file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: `/admin/books/${id}/cover`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })
}

export function upload(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: `/admin/books/upload`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })
}

export function getCategoryList() {
  return request({
    url: '/categories',
    method: 'get',
  })
}

export function addCategory(data) {
  return request({
    url: '/admin/categories',
    method: 'post',
    data,
  })
}

export function updateCategory(id, data) {
  return request({
    url: `/admin/categories/${id}`,
    method: 'put',
    data,
  })
}

export function deleteCategory(id) {
  return request({
    url: `/admin/categories/${id}`,
    method: 'delete',
  })
}

export function recommendBooksByCF() {
  return request({
    url: '/books/recommendBooksByCF',
    method: 'get',
  })
}
