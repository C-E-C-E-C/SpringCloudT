import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

/**
 * 开发环境仅将 `/api` 代理到网关 `gate-service`（默认 8080），
 * 由 Spring Cloud Gateway + Nacos 转发到各微服务，不在此直连各模块端口。
 */
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
});
