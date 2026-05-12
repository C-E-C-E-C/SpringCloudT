import { defineStore } from "pinia";
import { cartApi, getToken } from "@/api";
import type { CartApi } from "@/types";

const GUEST_CART_KEY = "mall_cart_guest_v1";

export interface CartItem {
  cartId?: number;
  id: number;
  title: string;
  price: number;
  image: string;
  quantity: number;
  spec?: string;
}

function readGuestCartFromStorage(): CartItem[] {
  if (getToken()) return [];
  try {
    const s = uni.getStorageSync(GUEST_CART_KEY) as string;
    if (!s || typeof s !== "string") return [];
    const arr = JSON.parse(s) as CartItem[];
    if (!Array.isArray(arr)) return [];
    return arr.filter((x) => x && typeof x.id === "number");
  } catch {
    return [];
  }
}

function writeGuestCartToStorage(items: CartItem[]) {
  if (getToken()) return;
  try {
    uni.setStorageSync(GUEST_CART_KEY, JSON.stringify(items));
  } catch {
    /* ignore */
  }
}

function clearGuestCartStorage() {
  try {
    uni.removeStorageSync(GUEST_CART_KEY);
  } catch {
    /* ignore */
  }
}

function rowToItem(c: CartApi): CartItem {
  const price = typeof c.price === "string" ? parseFloat(c.price) : Number(c.price);
  return {
    cartId: c.id != null ? Number(c.id) : undefined,
    id: Number(c.productId),
    title: (c.productName || "").trim() || "商品",
    price: Number.isFinite(price) ? price : 0,
    image: c.productImage || "",
    quantity: Math.max(1, c.quantity ?? 1),
  };
}

function snapshotName(title: string, spec?: string) {
  const t = (title || "").trim();
  const s = (spec || "").trim();
  return s ? `${t} / ${s}` : t;
}

export const useCartStore = defineStore("cart", {
  state: () => ({
    items: readGuestCartFromStorage() as CartItem[],
  }),
  getters: {
    count: (state) => state.items.reduce((sum, item) => sum + item.quantity, 0),
    totalAmount: (state) => state.items.reduce((sum, item) => sum + item.price * item.quantity, 0),
    isEmpty: (state) => state.items.length === 0,
  },
  actions: {
    async refreshFromServer() {
      if (!getToken()) return;
      const p = await cartApi.page({ pageNum: 1, pageSize: 200 });
      this.items = (p.records || []).map(rowToItem);
    },

    async mergeGuestCartToServer() {
      if (!getToken()) return;
      const snap = this.items.filter((it) => it.cartId == null);
      for (const it of snap) {
        await cartApi.add({
          productId: it.id,
          productName: snapshotName(it.title, it.spec),
          productImage: it.image || null,
          price: it.price,
          quantity: it.quantity,
          selected: 1,
        });
      }
      clearGuestCartStorage();
      await this.refreshFromServer();
    },

    clearLocal() {
      this.items = [];
      clearGuestCartStorage();
    },

    async addToCartItem(opts: {
      id: number;
      title: string;
      price: number;
      image: string;
      quantity: number;
      spec?: string;
    }) {
      const specKey = (opts.spec || "").trim();
      const n = Math.max(1, Math.floor(opts.quantity) || 1);

      if (getToken()) {
        await cartApi.add({
          productId: opts.id,
          productName: snapshotName(opts.title, specKey || undefined),
          productImage: opts.image || null,
          price: opts.price,
          quantity: n,
          selected: 1,
        });
        await this.refreshFromServer();
        return;
      }

      const target = this.items.find((it) => it.id === opts.id);
      if (target) {
        target.quantity += n;
        target.spec = specKey || undefined;
        target.price = opts.price;
        target.image = opts.image;
        target.title = opts.title;
      } else {
        this.items.push({
          id: opts.id,
          title: opts.title,
          price: opts.price,
          image: opts.image,
          quantity: n,
          spec: specKey || undefined,
        });
      }
      writeGuestCartToStorage(this.items);
    },

    async decrement(id: number) {
      const it = this.items.find((x) => x.id === id);
      if (!it) return;

      if (getToken() && it.cartId != null) {
        if (it.quantity <= 1) {
          await cartApi.remove(it.cartId);
        } else {
          await cartApi.update({
            id: it.cartId,
            productId: it.id,
            productName: snapshotName(it.title, it.spec),
            productImage: it.image || null,
            price: it.price,
            quantity: it.quantity - 1,
            selected: 1,
          });
        }
        await this.refreshFromServer();
        return;
      }

      if (it.quantity <= 1) {
        this.items = this.items.filter((x) => x.id !== id);
      } else {
        it.quantity -= 1;
      }
      writeGuestCartToStorage(this.items);
    },

    async remove(id: number) {
      const it = this.items.find((x) => x.id === id);
      if (getToken() && it?.cartId != null) {
        await cartApi.remove(it.cartId);
        await this.refreshFromServer();
        return;
      }
      this.items = this.items.filter((x) => x.id !== id);
      writeGuestCartToStorage(this.items);
    },

    async clear() {
      if (getToken()) {
        const copy = [...this.items];
        for (const row of copy) {
          if (row.cartId != null) {
            await cartApi.remove(row.cartId);
          }
        }
      }
      this.items = [];
      clearGuestCartStorage();
    },
  },
});
