import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
// 用户端前端 （friend）
export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
    }),
    Components({
      resolvers: [ElementPlusResolver()],
    }),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
//   server: {
//     proxy: {
//       "/dev-api": {
//         target: "http://127.0.0.1:19090/friend",
//         rewrite: (p) => p.replace(/^\/dev-api/, ""),
//       },
//     },
    //   },
    server: {
        port: 5174,  // 用户端前端端口（改成 5174）
        host: '0.0.0.0',
        proxy: {
          "/dev-api": {
            target: "http://127.0.0.1:9202",  // 用户端后端
            changeOrigin: true,
            rewrite: (p) => p.replace(/^\/dev-api/, ""),
          },
        },
      },
})
