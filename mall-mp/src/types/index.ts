/** 与 mall-frontend 一致，对应 Spring Result / MyBatis-Plus Page。 */
export type ApiResult<T> = { code: number; message: string; data: T };

export type PageData<T> = {
  records: T[];
  total: number;
  size?: number;
  current?: number;
};

export type UserLoginRequest = { username: string; password: string };
export type UserLoginResponse = {
  token: string;
  userId: number;
  username: string;
  nickname: string;
  avatar?: string;
  role?: string;
};

export type UserRegisterRequest = {
  username: string;
  password: string;
  email: string;
  code: string;
};

export type UserResetPasswordRequest = {
  email: string;
  code: string;
  newPassword: string;
};

export type ProductApi = {
  id: number;
  name: string;
  categoryId: number;
  price: number | string;
  marketPrice: number | string | null;
  stock: number;
  mainImage: string | null;
  sliderImages: string | null;
  detail: string | null;
  status: number;
  farmerId: number | null;
  createTime?: string;
  updateTime?: string;
};

export type ProductCategoryApi = {
  id: number;
  name: string;
  parentId: number;
  sort?: number;
  status?: number;
  createTime?: string;
};

export type CartApi = {
  id?: number;
  userId?: number;
  productId: number;
  productName?: string;
  productImage?: string | null;
  price: number | string;
  quantity: number;
  selected?: number;
  createTime?: string;
  updateTime?: string;
};

export type OrderApi = {
  id?: number;
  orderNo?: string;
  userId?: number;
  totalAmount?: number | string;
  payAmount?: number | string;
  payType?: number;
  status?: number;
  receiver?: string;
  phone?: string;
  address?: string;
  createTime?: string;
  payTime?: string;
  deliveryTime?: string;
  receiveTime?: string;
};

export type UserAddressApi = {
  id?: number;
  userId: number;
  receiver: string;
  phone: string;
  province?: string;
  city?: string;
  area?: string;
  detail: string;
  isDefault?: number;
  createTime?: string;
};

export type OrderItemApi = {
  id?: number;
  orderId?: number;
  orderNo?: string;
  productId?: number;
  productName?: string;
  productImage?: string | null;
  price: number | string;
  quantity: number;
  totalPrice: number | string;
};
