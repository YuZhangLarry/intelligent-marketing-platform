import { defineStore } from 'pinia'

type Theme = 'light' | 'dark'

interface AppState {
  sidebarOpened: boolean
  theme: Theme
}

export const useAppStore = defineStore('app', {
  state: (): AppState => ({
    sidebarOpened: true,
    theme: 'light'
  }),

  getters: {
    isDarkMode: (state: AppState): boolean => state.theme === 'dark'
  },

  actions: {
    toggleSidebar(): void {
      this.sidebarOpened = !this.sidebarOpened
    },

    setTheme(theme: Theme): void {
      this.theme = theme
    }
  },

  persist: true
})
