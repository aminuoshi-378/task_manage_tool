import { createPinia } from 'pinia'
import { useAuthStore } from '@/store/auth'

const pinia = createPinia()

export { pinia, useAuthStore }