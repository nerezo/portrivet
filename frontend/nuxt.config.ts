// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  compatibilityDate: '2025-07-15',
  devtools: { enabled: true },
  runtimeConfig: {
    public: {
      // Base URL of the protocol-adapter backend. Override with NUXT_PUBLIC_API_BASE.
      apiBase: 'http://localhost:8080'
    }
  }
})
