import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5174,
    proxy: {
      '/api/user-info': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '/api/user-address': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '/api/product-category': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/api/product-sub-image': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/api/product': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/api/cart': {
        target: 'http://localhost:8083',
        changeOrigin: true
      },
      '/api/order-item': {
        target: 'http://localhost:8084',
        changeOrigin: true
      },
      '/api/order': {
        target: 'http://localhost:8084',
        changeOrigin: true
      },
      '/api/pay-record': {
        target: 'http://localhost:8085',
        changeOrigin: true
      },
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
});