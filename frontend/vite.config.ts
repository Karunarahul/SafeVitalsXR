import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import basicSsl from '@vitejs/plugin-basic-ssl'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    react(),
    basicSsl() // Required for WebXR to function on local network (HTTPS)
  ],
  server: {
    host: true, // Listen on all local IPs
    port: 5173,
    strictPort: true
  }
})
