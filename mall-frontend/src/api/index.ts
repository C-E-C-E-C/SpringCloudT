/**
 * 与后端服务路径一一对应（经网关 8080 时前缀均为 /api）。
 * @see product-service, user-service, order-service, cart-service, pay-service
 */
export { http, getToken, setToken } from './http';
export * from './types';
export { productApi } from './productApi';
export { userApi } from './userApi';
export { cartApi } from './cartApi';
export { orderApi } from './orderApi';
export { orderItemApi } from './orderItemApi';
export { addressApi } from './addressApi';
export { uploadApi } from './uploadApi';
