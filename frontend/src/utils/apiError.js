export function getApiError(error) {
  const data = error.response?.data

  return {
    status: error.response?.status,
    code: data?.code || 'UNKNOWN_ERROR',
    message: data?.message || 'Đã xảy ra lỗi, vui lòng thử lại',
    fieldErrors: data?.fieldErrors || {},
  }
}
