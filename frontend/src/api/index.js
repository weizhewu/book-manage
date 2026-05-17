/**
 * API 接口统一管理
 *
 * 将所有后端接口按模块分类管理，方便前端页面调用。
 * 每个方法对应一个后端接口，参数和返回值与后端保持一致。
 */
import request from './request'

/* ==================== 认证相关接口 ==================== */

/** 管理员登录 */
export const adminLogin = (data) => request.post('/api/auth/admin/login', data)

/** 用户登录 */
export const userLogin = (data) => request.post('/api/auth/user/login', data)

/** 用户注册 */
export const userRegister = (data) => request.post('/api/auth/user/register', data)

/** 获取当前登录用户信息 */
export const getAuthInfo = () => request.get('/api/auth/info')

/** 修改密码（通用，根据token角色自动判断） */
export const updatePassword = (data) => request.put('/api/auth/password', data)

/* ==================== 管理员 - 数据看板 ==================== */

/** 获取首页统计数据 */
export const getStatistics = () => request.get('/api/admin/dashboard/statistics')

/* ==================== 管理员 - 用户管理 ==================== */

/** 分页查询用户列表 */
export const getUserPage = (params) => request.get('/api/admin/user/page', { params })

/** 新增用户 */
export const addUser = (data) => request.post('/api/admin/user', data)

/** 编辑用户 */
export const updateUser = (data) => request.put('/api/admin/user', data)

/** 删除用户 */
export const deleteUser = (id) => request.delete(`/api/admin/user/${id}`)

/** 修改用户状态 */
export const updateUserStatus = (id, status) => request.put(`/api/admin/user/status/${id}?status=${status}`)

/* ==================== 管理员 - 图书分类管理 ==================== */

/** 获取所有分类（带图书数量） */
export const getCategoryList = () => request.get('/api/admin/category/list')

/** 新增分类 */
export const addCategory = (data) => request.post('/api/admin/category', data)

/** 编辑分类 */
export const updateCategory = (data) => request.put('/api/admin/category', data)

/** 删除分类 */
export const deleteCategory = (id) => request.delete(`/api/admin/category/${id}`)

/* ==================== 管理员 - 图书管理 ==================== */

/** 分页查询图书列表（管理员） */
export const getAdminBookPage = (params) => request.get('/api/admin/book/page', { params })

/** 获取图书详情（管理员） */
export const getAdminBookDetail = (id) => request.get(`/api/admin/book/${id}`)

/** 新增图书 */
export const addBook = (data) => request.post('/api/admin/book', data)

/** 编辑图书 */
export const updateBook = (data) => request.put('/api/admin/book', data)

/** 删除图书 */
export const deleteBook = (id) => request.delete(`/api/admin/book/${id}`)

/* ==================== 管理员 - 借阅管理 ==================== */

/** 分页查询借阅记录 */
export const getBorrowPage = (params) => request.get('/api/admin/borrow/page', { params })

/** 审核通过 */
export const approveBorrow = (id) => request.put(`/api/admin/borrow/approve/${id}`)

/** 拒绝借阅 */
export const rejectBorrow = (id, data) => request.put(`/api/admin/borrow/reject/${id}`, data)

/** 确认归还 */
export const confirmReturn = (id) => request.put(`/api/admin/borrow/return/${id}`)

/** 批量标记逾期 */
export const markOverdue = () => request.put('/api/admin/borrow/overdue')

/** 删除借阅记录 */
export const deleteBorrow = (id) => request.delete(`/api/admin/borrow/${id}`)

/* ==================== 管理员 - 公告管理 ==================== */

/** 分页查询公告 */
export const getNoticePage = (params) => request.get('/api/admin/notice/page', { params })

/** 新增公告 */
export const addNotice = (data) => request.post('/api/admin/notice', data)

/** 编辑公告 */
export const updateNotice = (data) => request.put('/api/admin/notice', data)

/** 删除公告 */
export const deleteNotice = (id) => request.delete(`/api/admin/notice/${id}`)

/* ==================== 管理员 - 操作日志 ==================== */

/** 分页查询操作日志 */
export const getLogPage = (params) => request.get('/api/admin/log/page', { params })

/* ==================== 用户端 - 图书 ==================== */

/** 分页查询图书（用户端，仅上架图书） */
export const getBookPage = (params) => request.get('/api/user/book/page', { params })

/** 获取图书详情（用户端） */
export const getBookDetail = (id) => request.get(`/api/user/book/${id}`)

/** 获取最新图书 */
export const getNewBooks = () => request.get('/api/user/book/new')

/** 获取推荐图书 */
export const getRecommendBooks = () => request.get('/api/user/book/recommend')

/** 获取分类列表（用户端） */
export const getUserCategoryList = () => request.get('/api/user/book/category/list')

/* ==================== 用户端 - 借阅 ==================== */

/** 申请借阅 */
export const applyBorrow = (bookId) => request.post(`/api/user/borrow/apply/${bookId}`)

/** 申请归还 */
export const applyReturn = (id) => request.put(`/api/user/borrow/return/${id}`)

/** 我的借阅记录 */
export const getMyBorrows = (params) => request.get('/api/user/borrow/my', { params })

/* ==================== 用户端 - 公告 ==================== */

/** 获取已发布公告列表 */
export const getPublishedNotices = () => request.get('/api/user/notice/list')

/* ==================== 用户端 - 个人信息 ==================== */

/** 获取个人信息 */
export const getUserInfo = () => request.get('/api/user/info')

/** 更新个人信息 */
export const updateUserInfo = (data) => request.put('/api/user/info', data)

/** 修改密码（用户端） */
export const updateUserPassword = (data) => request.put('/api/user/info/password', data)
