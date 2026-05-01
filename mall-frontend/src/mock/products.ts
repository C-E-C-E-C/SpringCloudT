export interface Product {
  id: number;
  title: string;
  subtitle: string;
  price: number;
  stock: number;
  image: string;
  detail: string;
}

export const products: Product[] = [
  {
    id: 1,
    title: '云南蓝莓礼盒',
    subtitle: '冷链直达，爆汁鲜甜',
    price: 128,
    stock: 86,
    image: 'https://images.unsplash.com/photo-1498557850523-fd3d118b962e?auto=format&fit=crop&w=1200&q=80',
    detail: '精选高海拔产区果实，18mm+大果，适合家庭分享。'
  },
  {
    id: 2,
    title: '智利车厘子2kg',
    subtitle: 'JJ级，脆甜多汁',
    price: 238,
    stock: 42,
    image: 'https://images.unsplash.com/photo-1619566636858-adf3ef46400b?auto=format&fit=crop&w=1200&q=80',
    detail: '空运进口，果径更大，果梗新鲜，送礼更体面。'
  },
  {
    id: 3,
    title: '有机贝贝南瓜',
    subtitle: '粉糯香甜，蒸烤皆宜',
    price: 39,
    stock: 168,
    image: 'https://images.unsplash.com/photo-1502741338009-cac2772e18bc?auto=format&fit=crop&w=1200&q=80',
    detail: '基地直采，糖度高，低脂轻食优选。'
  },
  {
    id: 4,
    title: '阳光玫瑰葡萄',
    subtitle: '无籽脆甜，清新花香',
    price: 88,
    stock: 105,
    image: 'https://images.unsplash.com/photo-1537640538966-79f369143f8f?auto=format&fit=crop&w=1200&q=80',
    detail: '果粒均匀，口感清甜，适合下午茶拼盘。'
  }
];
