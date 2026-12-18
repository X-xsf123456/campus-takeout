import request from './request'

// 用户
export const loginByPassword = (data) => request.post('/user/user/loginByPassword', data)
export const loginByEmailCode = (data) => request.post('/user/user/loginByEmailCode', data)
export const register = (data) => request.post('/user/user/register', data)
export const resetPassword = (data) => request.post('/user/user/resetPassword', data)
export const sendEmailCode = (email, scene = 'register') =>
  request.post(`/user/user/sendEmailCode?email=${encodeURIComponent(email)}&scene=${scene}`)
export const getUserInfo = () => request.get('/user/user/info')
export const updateProfile = (data) => request.put('/user/user/profile', data)
export const uploadAvatar = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post('/user/user/uploadAvatar', form)
}

// 商家 / 菜品
export const listMerchants = () => request.get('/user/merchant/list')
export const getMerchant = (id) => request.get(`/user/merchant/${id}`)
export const listCategories = (type = 1) => request.get('/user/category/list', { params: { type } })
export const listDishes = (merchantId, categoryId) =>
  request.get('/user/dish/list', { params: { merchantId, categoryId } })
export const listSetmeals = (merchantId, categoryId) =>
  request.get('/user/setmeal/list', { params: { merchantId, categoryId } })
export const getSetmealDishes = (id) => request.get(`/user/setmeal/dish/${id}`)
export const listNotices = () => request.get('/user/notice/list')

// 购物车
export const addCart = (data) => request.post('/user/shoppingCart/add', data)
export const listCart = () => request.get('/user/shoppingCart/list')
export const subCart = (data) => request.post('/user/shoppingCart/sub', data)
export const cleanCart = () => request.delete('/user/shoppingCart/clean')

// 地址
export const listAddress = () => request.get('/user/addressBook/list')
export const getDefaultAddress = () => request.get('/user/addressBook/default')
export const addAddress = (data) => request.post('/user/addressBook', data)
export const updateAddress = (data) => request.put('/user/addressBook', data)
export const deleteAddress = (id) => request.delete(`/user/addressBook?id=${id}`)
export const setDefaultAddress = (id) => request.put('/user/addressBook/default', { id })

// 优惠券
export const listCoupons = () => request.get('/user/coupon/list')
export const getClaimableCouponCount = () => request.get('/user/coupon/claimableCount')
export const receiveCoupon = (id) => request.post(`/user/coupon/receive/${id}`)
export const myCoupons = (status) => request.get('/user/coupon/my', { params: { status } })
export const availableCoupons = (merchantId, amount) =>
  request.get('/user/coupon/available', { params: { merchantId, amount } })

// 订单
export const submitOrder = (data) => request.post('/user/order/submit', data)
export const payOrder = (data) => request.put('/user/order/payment', data)
export const listOrders = (page, pageSize, status) =>
  request.get('/user/order/historyOrders', { params: { page, pageSize, status } })
export const getOrderStatusCounts = () => request.get('/user/order/statusCounts')
export const getOrder = (id) => request.get(`/user/order/orderDetail/${id}`)
export const cancelOrder = (id) => request.put(`/user/order/cancel/${id}`)
export const deleteOrder = (id) => request.delete(`/user/order/delete/${id}`)
export const repeatOrder = (id) => request.post(`/user/order/repetition/${id}`)
export const remindOrder = (id) => request.get(`/user/order/reminder/${id}`)
export const getTracking = (id) => request.get(`/user/order/tracking/${id}`)

// 订单沟通
export const getChatList = () => request.get('/user/chat/list')
export const getChatUnread = () => request.get('/user/chat/unread')
export const sendChat = (data) => request.post('/user/chat/send', data)
export const uploadChatImage = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post('/user/chat/upload', form)
}
export const deleteChatMessage = (id) => request.post(`/user/chat/message/${id}/delete`)
export const recallChatMessage = (id) => request.post(`/user/chat/message/${id}/recall`)
export const deleteChatConversation = (orderId, peerRole) =>
  request.post(`/user/chat/conversation/${orderId}/delete?peerRole=${encodeURIComponent(peerRole)}`)
export const markChatRead = (orderId, peerRole) =>
  request.post(`/user/chat/read/${orderId}?peerRole=${encodeURIComponent(peerRole)}`)

// 评价
export const submitReview = (data) => request.post('/user/review/submit', data)
export const uploadReviewImage = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post('/user/review/upload', form)
}
export const getReview = (orderId) => request.get(`/user/review/order/${orderId}`)

export const listMerchantReviews = (merchantId) =>
  request.get('/user/review/merchant/' + merchantId, { params: { page: 1, pageSize: 20 } }).then((res) => res.records || [])

export const getAddress = (id) => request.get('/user/addressBook/' + id)
