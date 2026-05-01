import { defineStore } from 'pinia';
import type { Product } from '../mock/products';

export interface CartItem {
  /** 商品 ID，与 `CartApi.productId`、下单 `OrderItem.productId` 一致 */
  id: number;
  title: string;
  price: number;
  image: string;
  quantity: number;
  /** 展示用规格/备注，写入订单行 `productName` 快照时拼接进名称 */
  spec?: string;
}

export const useCartStore = defineStore('cart', {
  state: () => ({
    items: [] as CartItem[]
  }),
  getters: {
    count: (state) => state.items.reduce((sum, item) => sum + item.quantity, 0),
    totalAmount: (state) => state.items.reduce((sum, item) => sum + item.price * item.quantity, 0),
    isEmpty: (state) => state.items.length === 0
  },
  actions: {
    addProduct(product: Product) {
      const spec = (product as { spec?: string }).spec ?? product.subtitle;
      this.addToCartItem({
        id: product.id,
        title: product.title,
        price: product.price,
        image: product.image,
        quantity: 1,
        spec
      });
    },
    /** 同一商品 `id` 视为同一行，重复加入时累加数量。 */
    addToCartItem(opts: {
      id: number;
      title: string;
      price: number;
      image: string;
      quantity: number;
      spec?: string;
    }) {
      const specKey = (opts.spec || '').trim();
      const n = Math.max(1, Math.floor(opts.quantity) || 1);
      const target = this.items.find((it) => it.id === opts.id);
      if (target) {
        target.quantity += n;
        // 保持展示字段为最近一次选择，避免详情页规格变化后显示陈旧文案。
        target.spec = specKey || undefined;
        target.price = opts.price;
        target.image = opts.image;
        target.title = opts.title;
        return;
      }
      this.items.push({
        id: opts.id,
        title: opts.title,
        price: opts.price,
        image: opts.image,
        quantity: n,
        spec: specKey || undefined
      });
    },
    remove(id: number) {
      this.items = this.items.filter((it) => it.id !== id);
    },
    clear() {
      this.items = [];
    }
  }
});
