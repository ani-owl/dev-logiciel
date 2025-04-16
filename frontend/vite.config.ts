import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import vueDevTools from 'vite-plugin-vue-devtools';
import path from 'path';

export default defineConfig({
  server: {
    proxy: {
      '^/login': {
        target: 'http://localhost:8084',
        changeOrigin: true,
      },
      '^/register': {
        target: 'http://localhost:8084',
        changeOrigin: true,
      },
      '^/profile': {
        target: 'http://localhost:8084',
        changeOrigin: true,
      },
      '^/logout': {
        target: 'http://localhost:8084',
        changeOrigin: true,
      },
      '^/admin': {
        target: 'http://localhost:8084',
        changeOrigin: true,
      },
      '^/upload/photo_profile': {
        target: 'http://localhost:8084',
        rewrite: (path) => path.replace(/^\/upload\/photo_profile/, ''),
        changeOrigin: true,
      },
      '^/images': {
        target: 'http://localhost:8084',
        changeOrigin: true,
      },
    },
  },
  
  build: {
    outDir: 'target/dist',
    assetsDir: 'static',
  },
  resolve: {
    alias: {
      '@': path.resolve('src'),  
    },
  },
  plugins: [
    vue(),
    vueDevTools({ launchEditor: 'code' }),
  ],
});
