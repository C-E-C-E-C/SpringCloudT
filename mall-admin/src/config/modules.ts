export type ModuleConfig = {
  key: string;
  name: string;
  basePath: string;
  idField?: string;
};

export const moduleConfigs: ModuleConfig[] = [
  { key: 'user-info', name: '用户管理', basePath: '/user-info' },
  { key: 'user-address', name: '用户地址', basePath: '/user-address' },
  { key: 'product', name: '商品管理', basePath: '/product' },
  { key: 'product-category', name: '商品分类', basePath: '/product-category' },
  { key: 'product-sub-image', name: '商品副图', basePath: '/product-sub-image' },
  { key: 'order', name: '订单管理', basePath: '/order' },
  { key: 'order-item', name: '订单项管理', basePath: '/order-item' },
  { key: 'cart', name: '购物车管理', basePath: '/cart' },
  { key: 'pay-record', name: '支付记录', basePath: '/pay-record' }
];

export const moduleConfigMap = Object.fromEntries(
  moduleConfigs.map(item => [item.key, item])
) as Record<string, ModuleConfig>;
