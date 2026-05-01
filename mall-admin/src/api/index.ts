
import axios from 'axios';

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
});

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('adminToken');
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token;
    }
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data;
    if (res.code !== 200) {
      return Promise.reject(new Error(res.message || 'Error'));
    }
    return res;
  },
  error => {
    console.error('Request Error:', error);
    return Promise.reject(error);
  }
);

export default request;

export type PageQuery = {
  pageNum: number;
  pageSize: number;
  [key: string]: string | number | undefined;
};

export const adminApi = {
  login(payload: { username: string; password: string }) {
    return request.post('/user-info/login', payload);
  },
  page(basePath: string, params: PageQuery) {
    return request.get(`${basePath}/page`, { params });
  },
  detail(basePath: string, id: string | number) {
    return request.get(`${basePath}/${id}`);
  },
  create(basePath: string, payload: Record<string, unknown>) {
    return request.post(basePath, payload);
  },
  update(basePath: string, payload: Record<string, unknown>) {
    return request.put(basePath, payload);
  },
  remove(basePath: string, id: string | number) {
    return request.delete(`${basePath}/${id}`);
  },
  /** 单文件上传（如图片），需 multipart，后端返回 { url, filename, size, objectName } */
  uploadSingle(file: File) {
    const form = new FormData();
    form.append('file', file);
    // FormData 不手写 Content-Type，让浏览器自动带 boundary
    return request.post('/upload/single', form);
  }
};
