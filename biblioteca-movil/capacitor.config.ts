import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.library.movil',
  appName: 'Biblioteca',
  webDir: 'www',
  server: { androidScheme: 'http', cleartext: true }   // permite http al backend local
};

export default config;
