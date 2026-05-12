import { orderApi } from "@/api/orderApi";
import { orderItemApi } from "@/api/orderItemApi";
import type { UserAddressApi } from "@/types";
import type { CartItem } from "@/store/cart";

export const orderService = orderApi;

function snapshotProductName(item: CartItem) {
  const t = (item.title || "").trim();
  const s = (item.spec || "").trim();
  return s ? `${t} / ${s}` : t;
}

function fullAddressLine(a: UserAddressApi) {
  return [a.province, a.city, a.area, a.detail].filter(Boolean).join(" ").replace(/\s+/g, " ");
}

export async function submitOrderFromCart(opts: {
  userId: number;
  address: UserAddressApi;
  items: CartItem[];
}): Promise<void> {
  const { userId, address, items } = opts;
  if (items.length === 0) {
    throw new Error("购物车为空");
  }
  const lineSum = items.reduce((s, i) => s + i.price * i.quantity, 0);
  const totalStr = lineSum.toFixed(2);
  const addrText = fullAddressLine(address);
  const orderBody: Record<string, unknown> = {
    userId,
    totalAmount: totalStr,
    payAmount: totalStr,
    payType: 0,
    status: 0,
    receiver: address.receiver,
    phone: address.phone,
    address: addrText,
  };
  const created = await orderApi.create(orderBody);
  const orderNo = created.orderNo;
  const orderId = created.id != null ? Number(created.id) : NaN;
  if (!orderNo || Number.isNaN(orderId)) {
    throw new Error("已创建订单但未返回订单号或ID，请稍后在「我的订单」中查看。");
  }
  for (const item of items) {
    const lineTotal = (item.price * item.quantity).toFixed(2);
    await orderItemApi.save({
      orderId,
      orderNo,
      productId: item.id,
      productName: snapshotProductName(item),
      productImage: item.image || null,
      price: item.price.toFixed(2),
      quantity: item.quantity,
      totalPrice: lineTotal,
    });
  }
}