import './assets/main.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createI18n } from 'vue-i18n'

import en from './locales/en.json'
import it from './locales/it.json'

import App from './App.vue'
import router from './router'

const pinia = createPinia();
const i18n = createI18n({
  locale: navigator.language.split('-')[0] || 'en',
  fallbackLocale: 'en',
  messages: { en, it }
})
const app = createApp(App)

app.use(pinia);
app.use(i18n)
app.use(router);

app.mount('#app')
