import { defineConfig, type Plugin } from 'vite';
import react from '@vitejs/plugin-react';

/** No em or en dash in anything we ship, including bundled vendor strings. */
function noDash(): Plugin {
  const strip = (s: string) => s.replace(/[\u2010-\u2015\u2014]/g, '-');
  return {
    name: 'no-dash',
    generateBundle(_options, bundle) {
      for (const key of Object.keys(bundle)) {
        const chunk = bundle[key];
        if (chunk.type === 'chunk') chunk.code = strip(chunk.code);
        else if (typeof chunk.source === 'string') chunk.source = strip(chunk.source);
      }
    },
  };
}

export default defineConfig({
  plugins: [react(), noDash()],
  server: { port: 5180, open: false },
  build: { outDir: 'dist' },
});
