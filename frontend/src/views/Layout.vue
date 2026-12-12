<template>
  <div class="flex min-h-screen bg-apple-gray">
    <!-- Mobile Header -->
    <div class="lg:hidden fixed top-0 left-0 right-0 h-16 bg-white/80 backdrop-blur-xl border-b border-gray-200 z-20 flex items-center justify-between px-4">
      <div class="flex items-center gap-2">
        <span class="w-8 h-8 bg-black text-white rounded-lg flex items-center justify-center font-bold">B</span>
        <h1 class="text-lg font-bold text-gray-900">{{ t('common.brand') }}</h1>
      </div>
      <div class="flex items-center gap-2">
        <button
          @click="toggleLanguage"
          class="px-2.5 py-1.5 text-xs font-medium rounded-lg border border-gray-200 bg-white text-gray-700 hover:bg-gray-50 transition-colors"
        >
          {{ locale === 'zh-CN' ? 'EN' : '中文' }}
        </button>
        <button @click="isSidebarOpen = !isSidebarOpen" class="p-2 rounded-lg hover:bg-gray-100 text-gray-600">
          <Bars3Icon v-if="!isSidebarOpen" class="w-6 h-6" />
          <XMarkIcon v-else class="w-6 h-6" />
        </button>
      </div>
    </div>

    <!-- Mobile Backdrop -->
    <div
      v-if="isSidebarOpen"
      @click="isSidebarOpen = false"
      class="lg:hidden fixed inset-0 bg-black/20 backdrop-blur-sm z-30"
    ></div>

    <!-- Sidebar -->
    <aside
      class="fixed inset-y-0 left-0 w-64 bg-white/80 backdrop-blur-xl border-r border-gray-200 z-40 transform transition-transform duration-300 ease-in-out lg:translate-x-0 flex flex-col"
      :class="isSidebarOpen ? 'translate-x-0' : '-translate-x-full'"
    >
      <div class="p-6 hidden lg:block">
        <h1 class="text-xl font-bold text-gray-900 flex items-center gap-2">
          <span class="w-8 h-8 bg-black text-white rounded-lg flex items-center justify-center">B</span>
          {{ t('common.brand') }}
        </h1>
      </div>
      <div class="p-6 lg:hidden">
        <h2 class="text-xs font-semibold text-gray-400 uppercase tracking-wider">{{ t('common.menu') }}</h2>
      </div>
      <nav class="px-4 space-y-1 flex-1">
        <router-link
          v-for="item in navigation"
          :key="item.path"
          :to="item.path"
          @click="isSidebarOpen = false"
          class="flex items-center px-4 py-2.5 text-sm font-medium rounded-xl text-gray-600 hover:bg-gray-100 hover:text-gray-900 transition-colors"
          active-class="bg-gray-100 text-gray-900"
        >
          <component :is="item.icon" class="w-5 h-5 mr-3" />
          {{ t(item.labelKey) }}
        </router-link>
      </nav>

      <!-- Language Switcher Footer -->
      <div class="p-4 border-t border-gray-100">
        <button
          @click="toggleLanguage"
          class="w-full flex items-center justify-between px-3 py-2 text-xs font-medium rounded-xl bg-gray-50 hover:bg-gray-100 text-gray-700 transition-colors"
        >
          <span class="flex items-center gap-2">
            <LanguageIcon class="w-4 h-4 text-gray-500" />
            {{ t('common.language') }}
          </span>
          <span class="px-2 py-0.5 rounded-md bg-white border border-gray-200 text-gray-800">
            {{ locale === 'zh-CN' ? '中文' : 'English' }}
          </span>
        </button>
      </div>
    </aside>

    <!-- Main Content -->
    <main class="flex-1 lg:ml-64 p-4 pt-20 lg:p-8 lg:pt-8 w-full">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { setLocale } from '../i18n'
import {
  HomeIcon,
  DevicePhoneMobileIcon,
  BellIcon,
  DocumentTextIcon,
  KeyIcon,
  Cog6ToothIcon,
  Bars3Icon,
  XMarkIcon,
  LanguageIcon
} from '@heroicons/vue/24/outline'

const { t, locale } = useI18n()
const isSidebarOpen = ref(false)

const navigation = [
  { labelKey: 'nav.dashboard', path: '/', icon: HomeIcon },
  { labelKey: 'nav.devices', path: '/devices', icon: DevicePhoneMobileIcon },
  { labelKey: 'nav.notices', path: '/notices', icon: BellIcon },
  { labelKey: 'nav.logs', path: '/logs', icon: DocumentTextIcon },
  { labelKey: 'nav.apiAccess', path: '/api-access', icon: KeyIcon },
  { labelKey: 'nav.settings', path: '/settings', icon: Cog6ToothIcon }
]

const toggleLanguage = () => {
  setLocale(locale.value === 'zh-CN' ? 'en-US' : 'zh-CN')
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
