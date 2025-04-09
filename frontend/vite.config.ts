import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import vueDevTools from 'vite-plugin-vue-devtools';
import path from 'path';

export default defineConfig({
  server: {
    proxy: {

      '^/auth': { 
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '^/images': {
        target: 'http://localhost:8081', // Backend Spring Boot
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
