import request from './request'

// ==================== 认证 ====================
export const login = (data) => request.post('/admin/employee/login', data)
export const logout = () => request.post('/admin/employee/logout')
export const getProfile = () => request.get('/admin/employee/profile')
export const getBadges = () => request.get('/admin/badges')
export const getReminders = () => request.get('/admin/badges/reminders')
export const ackReminder = (id) => request.post(`/admin/badges/reminders/${id}/ack`)
export const getChatList = () => request.get('/admin/chat/list')
export const getChatUnread = () => request.get('/admin/chat/unread')
export const sendChat = (data) => request.post('/admin/chat/send', data)
export const deleteChatMessage = (id) => request.post(`/admin/chat/message/${id}/delete`)
export const recallChatMessage = (id) => request.post(`/admin/chat/message/${id}/recall`)
export const deleteChatConversation = (orderId) => request.post(`/admin/chat/conversation/${orderId}/delete`)
export const markChatRead = (orderId) => request.post(`/admin/chat/read/${orderId}`)

// ==================== 首页 / 统计 ====================
export const getDashboard = () => request.get('/admin/workspace/dashboard')
export const getTurnoverTrend = (params) => request.get('/admin/stats/turnover', { params })
export const getOrderTrend = (params) => request.get('/admin/stats/orders', { params })
export const getUserGrowth = (params) => request.get('/admin/stats/users', { params })
export const getOrderStatusStats = (params) => request.get('/admin/stats/orderStatus', { params })
export const getMerchantRanking = (params) => request.get('/admin/stats/merchantRanking', { params })
export const getCategorySales = (params) => request.get('/admin/stats/categorySales', { params })
export const getTopDishes = (params) => request.get('/admin/stats/topDishes', { params })
export const getRiderRanking = (params) => request.get('/admin/stats/riderRanking', { params })

// ==================== 商家 ====================
export const pageMerchants = (params) => request.get('/admin/merchant/page', { params })
export const listMerchants = () => request.get('/admin/merchant/list')
export const getMerchant = (id) => request.get(`/admin/merchant/${id}`)
export const saveMerchant = (data) => request.post('/admin/merchant', data)
export const updateMerchant = (data) => request.put('/admin/merchant', data)
export const updateMerchantStatus = (id, status) =>
  request.post(`/admin/merchant/status/${status}?id=${id}`)
export const deleteMerchant = (id) => request.delete(`/admin/merchant/${id}`)
export const deleteMerchants = (ids) => request.delete('/admin/merchant/batch', { data: ids })

// ==================== 员工 ====================
export const pageEmployees = (params) => request.get('/admin/employee/page', { params })
export const getEmployee = (id) => request.get(`/admin/employee/${id}`)
export const saveEmployee = (data) => request.post('/admin/employee', data)
export const updateEmployee = (data) => request.put('/admin/employee', data)
export const updateEmployeeAvatar = (avatar) => request.put('/admin/employee/avatar', { avatar })
export const updateEmployeeStatus = (id, status) =>
  request.post(`/admin/employee/status/${status}?id=${id}`)
export const resetEmployeePassword = (id) => request.post(`/admin/employee/reset/${id}`)
export const updateEmployeePassword = (id, password) =>
  request.put('/admin/employee/password', { id, password })
export const deleteEmployee = (id) => request.delete(`/admin/employee/${id}`)
export const deleteEmployees = (ids) => request.delete('/admin/employee/batch', { data: ids })

// ==================== 用户 ====================
export const pageUsers = (params) => request.get('/admin/user/page', { params })
export const updateUserStatus = (id, status) => request.post(`/admin/user/status/${status}?id=${id}`)
export const deleteUser = (id) => request.delete(`/admin/user/${id}`)
export const deleteUsers = (ids) => request.delete('/admin/user/batch', { data: ids })

// ==================== 分类 ====================
export const pageCategories = (params) => request.get('/admin/category/page', { params })
export const listCategories = (type) => request.get('/admin/category/list', { params: { type } })
export const saveCategory = (data) => request.post('/admin/category', data)
export const updateCategory = (data) => request.put('/admin/category', data)
export const deleteCategory = (id) => request.delete(`/admin/category?id=${id}`)
export const updateCategoryStatus = (id, status) =>
  request.post(`/admin/category/status/${status}?id=${id}`)

// ==================== 菜品 ====================
export const pageDishes = (params) => request.get('/admin/dish/page', { params })
export const getDish = (id) => request.get(`/admin/dish/${id}`)
export const saveDish = (data) => request.post('/admin/dish', data)
export const updateDish = (data) => request.put('/admin/dish', data)
export const deleteDishes = (ids) => request.delete('/admin/dish', { params: { ids: ids.join(',') } })
export const updateDishStatus = (id, status) =>
  request.post(`/admin/dish/status/${status}?id=${id}`)
export const updateDishStock = (data) => request.put('/admin/dish/stock', data)
export const getWarningDishes = () => request.get('/admin/dish/warning')
export const listDishByCategory = (categoryId) =>
  request.get('/admin/dish/list', { params: { categoryId } })

// ==================== 套餐 ====================
export const pageSetmeals = (params) => request.get('/admin/setmeal/page', { params })
export const getSetmeal = (id) => request.get(`/admin/setmeal/${id}`)
export const saveSetmeal = (data) => request.post('/admin/setmeal', data)
export const updateSetmeal = (data) => request.put('/admin/setmeal', data)
export const deleteSetmeals = (ids) =>
  request.delete('/admin/setmeal', { params: { ids: ids.join(',') } })
export const updateSetmealStatus = (id, status) =>
  request.post(`/admin/setmeal/status/${status}?id=${id}`)

// ==================== 订单 ====================
export const pageOrders = (params) => request.get('/admin/order/conditionSearch', { params })
export const getOrderStatistics = (params) => request.get('/admin/order/statistics', { params })
export const getOrderDetail = (id) => request.get(`/admin/order/details/${id}`)
export const getOrderTracking = (id) => request.get(`/admin/order/tracking/${id}`)
export const confirmOrder = (id) => request.put('/admin/order/confirm', { id })
export const rejectOrder = (data) => request.put('/admin/order/rejection', data)
export const cancelOrder = (data) => request.put('/admin/order/cancel', data)
export const deliverOrder = (id) => request.put(`/admin/order/delivery/${id}`)
export const completeOrder = (id) => request.put(`/admin/order/complete/${id}`)
export const assignRider = (id, riderId) =>
  request.post(`/admin/order/assign/${id}?riderId=${riderId}`)
export const riderPool = () => request.get('/admin/order/rider/pool')
export const riderMine = () => request.get('/admin/order/rider/mine')
export const riderGrab = (id) => request.post(`/admin/order/rider/grab/${id}`)
export const riderComplete = (id) => request.post(`/admin/order/rider/complete/${id}`)

// ==================== 优惠券 ====================
export const pageCoupons = (params) => request.get('/admin/coupon/page', { params })
export const saveCoupon = (data) => request.post('/admin/coupon', data)
export const updateCoupon = (data) => request.put('/admin/coupon', data)
export const updateCouponStatus = (id, status) =>
  request.post(`/admin/coupon/status/${status}?id=${id}`)
export const deleteCoupons = (ids) => request.delete('/admin/coupon/batch', { data: ids })
export const getCouponStats = (id) => request.get(`/admin/coupon/stats/${id}`)

// ==================== 评价 ====================
export const pageReviews = (params) => request.get('/admin/review/page', { params })
export const getReviewStats = () => request.get('/admin/review/stats')
export const replyReview = (data) => request.put('/admin/review/reply', data)
export const updateReviewStatus = (id, status) =>
  request.post(`/admin/review/status/${status}?id=${id}`)
export const deleteReview = (id) => request.delete(`/admin/review/${id}`)

// ==================== 上传 ====================
export const uploadFile = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post('/admin/common/upload', form)
}
