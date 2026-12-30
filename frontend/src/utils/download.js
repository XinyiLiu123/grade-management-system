/**
 * 下载后端返回的文件流（用于 Excel 导出）
 * @param {Object} response axios 响应对象
 * @param {String} fallbackName 默认文件名
 */
export function downloadBlob(response, fallbackName = 'download.xlsx') {
  const disposition = response.headers?.['content-disposition'] || ''
  let fileName = fallbackName
  const match = /filename\*=UTF-8''([^;]+)/i.exec(disposition)
  if (match && match[1]) {
    fileName = decodeURIComponent(match[1])
  }
  const blob = new Blob([response.data], {
    type: response.headers?.['content-type'] || 'application/octet-stream'
  })
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = fileName
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}
