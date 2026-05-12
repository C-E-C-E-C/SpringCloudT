import type { ProductApi } from "@/types";

/** 与 mall-frontend 列表展示字段一致 */
export type DisplayProduct = {
  id: number;
  title: string;
  sub: string;
  price: string;
  rate: string;
  categoryId: number;
  image: string;
};

const placeholder = "https://placehold.co/400x400/f8f4f0/5c4033?text=无图";

export function toDisplayProduct(p: ProductApi): DisplayProduct {
  const sub =
    p.detail && String(p.detail).trim() !== "" ? String(p.detail).slice(0, 60) : "—";
  const main = p.mainImage && p.mainImage.trim() ? p.mainImage : placeholder;
  return {
    id: Number(p.id),
    title: p.name,
    sub,
    price: formatMoney(p.price),
    rate: "4.8",
    categoryId: p.categoryId,
    image: main,
  };
}

function formatMoney(v: number | string) {
  const n = typeof v === "number" ? v : parseFloat(String(v));
  if (Number.isNaN(n)) {
    return "0.00";
  }
  return n.toFixed(2);
}

export function toDetailProduct(p: ProductApi) {
  const imgs: string[] = [];
  if (p.mainImage && p.mainImage.trim()) {
    imgs.push(p.mainImage);
  }
  if (p.sliderImages && p.sliderImages.trim()) {
    p.sliderImages
      .split(",")
      .map((s) => s.trim())
      .filter(Boolean)
      .forEach((s) => imgs.push(s));
  }
  if (imgs.length === 0) {
    imgs.push(placeholder);
  }
  return {
    id: p.id,
    title: p.name,
    desc: p.detail && p.detail.trim() ? p.detail : "—",
    stock: p.stock ?? 0,
    price: formatMoney(p.price),
    origin: p.marketPrice != null ? formatMoney(p.marketPrice) : formatMoney(p.price),
    mainImage: imgs[0],
    thumbs: imgs,
  };
}
