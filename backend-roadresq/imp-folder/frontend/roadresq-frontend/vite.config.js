import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { fileURLToPath, URL } from 'node:url';

export default defineConfig({
  plugins: [react()],
  resolve: {
    // lets us write  import x from '@/api/authApi'  instead of  '../../../api/authApi'
    alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) },
  },
  // The gateway only allows http://localhost:5173 and :3000, so never silently switch ports.
  server: { port: 5173, strictPort: true },
});
