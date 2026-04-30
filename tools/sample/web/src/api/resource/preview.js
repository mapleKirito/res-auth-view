import request from '@/utils/request';

/**
 * 获取一次性预览地址
 * @param {Object} params - 请求参数
 * @param {string} params.resourceId - 资源ID或相对路径
 * @returns {Promise} - 返回预览地址
 */
export function getOneTimePreviewUrl(params) {
  return request({
    url: '/avt/preview',
    method: 'post',
    data: params
  });
}
