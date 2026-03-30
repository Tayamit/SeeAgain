import request from './request'

/**
 * 上传图片并自动处理（转盲文）
 * @param {File} file - 图片文件
 * @param {number} userId - 用户ID（可选）
 * @returns {Promise} 返回 ImageUploadVO
 */
export function uploadImage(file, userId) {
  const formData = new FormData()
  formData.append('file', file)
  if (userId) {
    formData.append('userId', userId)
  }

  return request({
    url: '/image/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 查询上传记录详情
 * @param {number} uploadId - 上传记录ID
 * @returns {Promise}
 */
export function getImageDetail(uploadId) {
  return request({
    url: '/image/detail',
    method: 'get',
    params: { uploadId }
  })
}

/**
 * 查询用户的上传记录列表
 * @param {number} userId - 用户ID
 * @returns {Promise}
 */
export function getImageList(userId) {
  return request({
    url: '/image/list',
    method: 'get',
    params: { userId }
  })
}

/**
 * 删除上传记录
 * @param {number} uploadId - 上传记录ID
 * @param {number} userId - 用户ID
 * @returns {Promise}
 */
export function deleteImage(uploadId, userId) {
  return request({
    url: '/image/delete',
    method: 'delete',
    params: { uploadId, userId }
  })
}