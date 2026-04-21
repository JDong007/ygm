import path from 'node:path'
import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

export default defineConfig({
  plugins: [uni()],
  /**
   * Dart Sass：uni-ui 等依赖仍使用 @import / 全局 color 函数（如 mix），在新版 Sass 下会大量弃用提示。
   * 见 https://sass-lang.com/d/import 、https://sass-lang.com/d/color-functions 、https://sass-lang.com/d/legacy-js-api
   * 根治需上游升级；此处仅静默来自依赖的已知弃用，避免阻塞本地 dev/build。
   */
  css: {
    preprocessorOptions: {
      scss: {
        silenceDeprecations: ['legacy-js-api', 'import', 'color-functions', 'global-builtin'],
        quietDeps: true,
      },
    },
  },
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src'),
    },
    /** 避免多份 vue / uni-shared 导致 H5 运行期 import 与预构建不一致 */
    dedupe: ['vue', '@dcloudio/uni-shared'],
  },
  optimizeDeps: {
    /** 勿对 uni-shared 做 esbuild 预打包，否则会丢 named export（如 UTSJSONObject） */
    exclude: ['@dcloudio/uni-shared'],
  },
})
