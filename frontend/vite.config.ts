import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import vueDevTools from 'vite-plugin-vue-devtools';
import path from 'path';

export default defineConfig({
  server: {
    proxy: {
      '^/images': {
        target: 'http://localhost:8084', // Backend Spring Boot
      },

      '/api': {
        target: 'http://localhost:8084',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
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
