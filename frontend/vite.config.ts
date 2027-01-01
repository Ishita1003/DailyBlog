import { defineConfig, type UserConfig } from 'vite'
import react from '@vitejs/plugin-react'

type TestConfig = UserConfig & { test: { environment: string; setupFiles: string } }

export default defineConfig({
  plugins: [react()],
  server: { proxy: { '/api': 'http://localhost:8080' } },
  test: { environment: 'jsdom', setupFiles: './src/testSetup.ts' },
} as TestConfig)
