import {defineConfig, loadEnv} from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig(({mode}) => {
    const env = loadEnv(mode, process.cwd(), '');
    const target = env.API_TARGET || 'http://localhost:8090';
    // /auth тоже проксируется: там вход, регистрация и обновление токенов (refresh-cookie с path=/auth).
    const proxy = {
        '/api': {target, changeOrigin: true},
        '/auth': {target, changeOrigin: true},
    };
    return {
        plugins: [react()],
        server: {host: '127.0.0.1', port: 5173, strictPort: true, proxy},
        preview: {host: '127.0.0.1', port: 4173, proxy},
        test: {environment: 'jsdom', setupFiles: ['./src/test/setup.js']},
    };
});
