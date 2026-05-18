import './assets/main.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createI18n } from 'vue-i18n'
import { vOnClickOutside } from '@vueuse/components'

import en from './locales/en.json'
import it from './locales/it.json'

import App from './App.vue'
import router from './router'

const savedLocale = localStorage.getItem('locale') || 'en'

const pinia = createPinia();
const i18n = createI18n({
  legacy: false,
  locale: savedLocale,
  fallbackLocale: 'en',
  messages: { en, it }
})
const app = createApp(App)

app.use(pinia);
app.use(i18n)
app.use(router);
app.directive('click-outside', vOnClickOutside)

app.mount('#app')
