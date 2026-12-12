<template>
  <div class="max-w-6xl mx-auto space-y-6">
    <!-- Header -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">{{ t('apiAccess.title') }}</h1>
        <p class="text-sm text-gray-500 mt-1">{{ t('apiAccess.subtitle') }}</p>
      </div>
      <div class="flex items-center gap-2">
        <button
          v-if="activeTab === 'keys'"
          @click="openCreateKeyModal"
          class="px-4 py-2 bg-black text-white text-sm font-medium rounded-xl hover:bg-gray-800 transition-colors flex items-center gap-2"
        >
          <PlusIcon class="w-4 h-4" />
          {{ t('apiAccess.createKey') }}
        </button>
        <button
          v-else
          @click="openWhitelistModal()"
          class="px-4 py-2 bg-black text-white text-sm font-medium rounded-xl hover:bg-gray-800 transition-colors flex items-center gap-2"
        >
          <PlusIcon class="w-4 h-4" />
          {{ t('apiAccess.addWhitelist') }}
        </button>
      </div>
    </div>

    <!-- Tabs -->
    <div class="flex gap-2 border-b border-gray-200">
      <button
        @click="activeTab = 'keys'"
        class="px-4 py-2.5 text-sm font-medium border-b-2 transition-colors flex items-center gap-2"
        :class="activeTab === 'keys' ? 'border-black text-gray-900' : 'border-transparent text-gray-500 hover:text-gray-700'"
      >
        <KeyIcon class="w-4 h-4" />
        {{ t('apiAccess.tabKeys') }}
      </button>
      <button
        @click="activeTab = 'whitelist'"
        class="px-4 py-2.5 text-sm font-medium border-b-2 transition-colors flex items-center gap-2"
        :class="activeTab === 'whitelist' ? 'border-black text-gray-900' : 'border-transparent text-gray-500 hover:text-gray-700'"
      >
        <ShieldCheckIcon class="w-4 h-4" />
        {{ t('apiAccess.tabWhitelist') }}
      </button>
    </div>

    <!-- Alert Banner -->
    <div v-if="feedback.message" class="p-3.5 rounded-xl text-sm flex items-center justify-between"
         :class="feedback.type === 'error' ? 'bg-red-50 text-red-700 border border-red-200' : 'bg-green-50 text-green-700 border border-green-200'">
      <span>{{ feedback.message }}</span>
      <button @click="feedback.message = ''" class="text-xs underline">{{ t('common.close') }}</button>
    </div>

    <!-- Tab 1: API Keys -->
    <div v-if="activeTab === 'keys'" class="space-y-4">
      <div class="p-4 bg-blue-50/70 border border-blue-100 rounded-2xl text-xs sm:text-sm text-blue-800">
        {{ t('apiAccess.keyIsolationHint') }}
      </div>

      <div class="bg-white rounded-2xl border border-gray-200 overflow-hidden shadow-sm">
        <div v-if="loadingKeys" class="p-8 text-center text-gray-400 text-sm">{{ t('common.loading') }}</div>
        <div v-else-if="apiKeys.length === 0" class="p-12 text-center text-gray-400 text-sm">
          {{ t('apiAccess.emptyKeys') }}
        </div>
        <div v-else class="overflow-x-auto">
          <table class="w-full text-left border-collapse">
            <thead>
              <tr class="border-b border-gray-100 bg-gray-50/60 text-xs font-semibold text-gray-500 uppercase">
                <th class="py-3 px-4">{{ t('apiAccess.keyName') }}</th>
                <th class="py-3 px-4">{{ t('apiAccess.keyPrefix') }}</th>
                <th class="py-3 px-4">{{ t('common.status') }}</th>
                <th class="py-3 px-4">{{ t('apiAccess.expiresAt') }}</th>
                <th class="py-3 px-4">{{ t('apiAccess.lastUsed') }}</th>
                <th class="py-3 px-4 text-right">{{ t('common.actions') }}</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 text-sm">
              <tr v-for="item in apiKeys" :key="item.id" class="hover:bg-gray-50/50">
                <td class="py-3.5 px-4 font-medium text-gray-900">{{ item.name }}</td>
                <td class="py-3.5 px-4 font-mono text-xs text-gray-600">{{ item.keyPrefix }}</td>
                <td class="py-3.5 px-4">
                  <span v-if="isExpired(item)" class="px-2.5 py-0.5 rounded-full text-xs font-medium bg-amber-100 text-amber-800">
                    {{ t('common.expired') }}
                  </span>
                  <span v-else-if="item.status === 'ACTIVE'" class="px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-700">
                    {{ t('common.active') }}
                  </span>
                  <span v-else class="px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-600">
                    {{ t('common.disabled') }}
                  </span>
                </td>
                <td class="py-3.5 px-4 text-gray-600 text-xs">
                  {{ item.expiresAt ? formatDate(item.expiresAt) : t('common.neverExpires') }}
                </td>
                <td class="py-3.5 px-4 text-gray-500 text-xs">
                  <div v-if="item.lastUsedAt">
                    <div>{{ formatDate(item.lastUsedAt) }}</div>
                    <div class="font-mono text-[11px] text-gray-400">{{ item.lastUsedIp || '-' }}</div>
                  </div>
                  <span v-else>{{ t('apiAccess.neverUsed') }}</span>
                </td>
                <td class="py-3.5 px-4 text-right space-x-2 whitespace-nowrap">
                  <button
                    @click="toggleKeyStatus(item)"
                    class="px-2.5 py-1 text-xs rounded-lg border border-gray-200 hover:bg-gray-100 text-gray-700"
                  >
                    {{ item.status === 'ACTIVE' ? t('common.disable') : t('common.enable') }}
                  </button>
                  <button
                    @click="handleDeleteKey(item)"
                    class="px-2.5 py-1 text-xs rounded-lg border border-red-200 text-red-600 hover:bg-red-50"
                  >
                    {{ t('common.delete') }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- Tab 2: IP Whitelist -->
    <div v-else class="space-y-4">
      <div class="p-4 bg-emerald-50/70 border border-emerald-100 rounded-2xl text-xs sm:text-sm text-emerald-800">
        {{ t('apiAccess.whitelistHint') }}
      </div>

      <div class="bg-white rounded-2xl border border-gray-200 overflow-hidden shadow-sm">
        <div v-if="loadingWhitelist" class="p-8 text-center text-gray-400 text-sm">{{ t('common.loading') }}</div>
        <div v-else-if="whitelist.length === 0" class="p-12 text-center text-gray-400 text-sm">
          {{ t('apiAccess.emptyWhitelist') }}
        </div>
        <div v-else class="overflow-x-auto">
          <table class="w-full text-left border-collapse">
            <thead>
              <tr class="border-b border-gray-100 bg-gray-50/60 text-xs font-semibold text-gray-500 uppercase">
                <th class="py-3 px-4">{{ t('apiAccess.cidrLabel') }}</th>
                <th class="py-3 px-4">{{ t('apiAccess.remarkLabel') }}</th>
                <th class="py-3 px-4">{{ t('common.status') }}</th>
                <th class="py-3 px-4 text-right">{{ t('common.actions') }}</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 text-sm">
              <tr v-for="rule in whitelist" :key="rule.id" class="hover:bg-gray-50/50">
                <td class="py-3.5 px-4 font-mono text-xs font-medium text-gray-900">{{ rule.cidr }}</td>
                <td class="py-3.5 px-4 text-gray-600">{{ rule.remark || '-' }}</td>
                <td class="py-3.5 px-4">
                  <span v-if="rule.status === 'ACTIVE'" class="px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-700">
                    {{ t('common.active') }}
                  </span>
                  <span v-else class="px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-600">
                    {{ t('common.disabled') }}
                  </span>
                </td>
                <td class="py-3.5 px-4 text-right space-x-2 whitespace-nowrap">
                  <button
                    @click="toggleWhitelistStatus(rule)"
                    class="px-2.5 py-1 text-xs rounded-lg border border-gray-200 hover:bg-gray-100 text-gray-700"
                  >
                    {{ rule.status === 'ACTIVE' ? t('common.disable') : t('common.enable') }}
                  </button>
                  <button
                    @click="openWhitelistModal(rule)"
                    class="px-2.5 py-1 text-xs rounded-lg border border-gray-200 hover:bg-gray-100 text-gray-700"
                  >
                    {{ t('common.edit') }}
                  </button>
                  <button
                    @click="handleDeleteWhitelist(rule)"
                    class="px-2.5 py-1 text-xs rounded-lg border border-red-200 text-red-600 hover:bg-red-50"
                  >
                    {{ t('common.delete') }}
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- Create API Key Modal -->
    <div v-if="showCreateKeyModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm p-4">
      <div class="bg-white rounded-2xl max-w-md w-full p-6 space-y-5 shadow-xl">
        <h3 class="text-lg font-bold text-gray-900">{{ t('apiAccess.createKey') }}</h3>
        <div class="space-y-4">
          <div>
            <label class="block text-xs font-medium text-gray-700 mb-1.5">{{ t('apiAccess.keyName') }}</label>
            <input
              v-model="keyForm.name"
              type="text"
              :placeholder="t('apiAccess.keyNamePlaceholder')"
              class="w-full px-3.5 py-2 text-sm border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-black"
            />
          </div>
          <div>
            <label class="block text-xs font-medium text-gray-700 mb-1.5">{{ t('apiAccess.expirationPreset') }}</label>
            <div class="grid grid-cols-3 gap-2">
              <button
                v-for="opt in expirationPresets"
                :key="opt.value"
                type="button"
                @click="keyForm.preset = opt.value"
                class="px-2.5 py-2 text-xs rounded-xl border transition-colors"
                :class="keyForm.preset === opt.value ? 'bg-black text-white border-black' : 'bg-white text-gray-700 border-gray-200 hover:bg-gray-50'"
              >
                {{ t(opt.labelKey) }}
              </button>
            </div>
          </div>
          <div v-if="keyForm.preset === 'custom'">
            <label class="block text-xs font-medium text-gray-700 mb-1.5">{{ t('apiAccess.customExpireTime') }}</label>
            <input
              v-model="keyForm.customDate"
              type="datetime-local"
              class="w-full px-3.5 py-2 text-sm border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-black"
            />
          </div>
        </div>
        <div class="flex justify-end gap-2 pt-2">
          <button @click="showCreateKeyModal = false" class="px-4 py-2 text-sm rounded-xl border border-gray-200 hover:bg-gray-50">
            {{ t('common.cancel') }}
          </button>
          <button
            @click="submitCreateKey"
            :disabled="submitting"
            class="px-4 py-2 text-sm rounded-xl bg-black text-white hover:bg-gray-800 disabled:opacity-50"
          >
            {{ t('common.create') }}
          </button>
        </div>
      </div>
    </div>

    <!-- Created Key One-Time Display Modal -->
    <div v-if="createdRawKey" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm p-4">
      <div class="bg-white rounded-2xl max-w-lg w-full p-6 space-y-4 shadow-xl">
        <h3 class="text-lg font-bold text-gray-900">{{ t('apiAccess.keyCreatedTitle') }}</h3>
        <div class="p-3 bg-amber-50 border border-amber-200 rounded-xl text-xs text-amber-800">
          {{ t('apiAccess.keyCreatedWarning') }}
        </div>
        <div class="flex items-center gap-2">
          <input
            :value="createdRawKey"
            readonly
            class="flex-1 px-3 py-2 font-mono text-xs bg-gray-50 border border-gray-200 rounded-xl"
          />
          <button
            @click="copyText(createdRawKey, 'key')"
            class="px-3.5 py-2 text-xs font-medium rounded-xl bg-black text-white hover:bg-gray-800"
          >
            {{ copiedField === 'key' ? t('common.copied') : t('common.copy') }}
          </button>
        </div>
        <div>
          <div class="flex items-center justify-between mb-1">
            <span class="text-xs font-medium text-gray-600">{{ t('apiAccess.curlExample') }}</span>
            <button @click="copyText(curlSnippet, 'curl')" class="text-xs text-blue-600 hover:underline">
              {{ copiedField === 'curl' ? t('common.copied') : t('common.copy') }}
            </button>
          </div>
          <pre class="p-3 bg-gray-900 text-gray-100 rounded-xl text-xs overflow-x-auto">{{ curlSnippet }}</pre>
        </div>
        <div class="flex justify-end pt-2">
          <button @click="createdRawKey = ''" class="px-4 py-2 text-sm rounded-xl bg-black text-white hover:bg-gray-800">
            {{ t('common.close') }}
          </button>
        </div>
      </div>
    </div>

    <!-- Whitelist Add/Edit Modal -->
    <div v-if="showWhitelistModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm p-4">
      <div class="bg-white rounded-2xl max-w-md w-full p-6 space-y-5 shadow-xl">
        <h3 class="text-lg font-bold text-gray-900">
          {{ whitelistForm.id ? t('apiAccess.editWhitelist') : t('apiAccess.addWhitelist') }}
        </h3>
        <div class="space-y-4">
          <div>
            <label class="block text-xs font-medium text-gray-700 mb-1.5">{{ t('apiAccess.cidrLabel') }}</label>
            <input
              v-model="whitelistForm.cidr"
              type="text"
              :placeholder="t('apiAccess.cidrPlaceholder')"
              class="w-full px-3.5 py-2 font-mono text-sm border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-black"
            />
          </div>
          <div>
            <label class="block text-xs font-medium text-gray-500 mb-1.5">{{ t('apiAccess.quickPresets') }}</label>
            <div class="flex flex-wrap gap-1.5">
              <button
                v-for="preset in subnetPresets"
                :key="preset.cidr"
                type="button"
                @click="applySubnetPreset(preset)"
                class="px-2.5 py-1 text-xs rounded-lg bg-gray-100 hover:bg-gray-200 text-gray-700 transition-colors"
              >
                {{ t(preset.labelKey) }}
              </button>
            </div>
          </div>
          <div>
            <label class="block text-xs font-medium text-gray-700 mb-1.5">{{ t('apiAccess.remarkLabel') }}</label>
            <input
              v-model="whitelistForm.remark"
              type="text"
              :placeholder="t('apiAccess.remarkPlaceholder')"
              class="w-full px-3.5 py-2 text-sm border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-black"
            />
          </div>
        </div>
        <div class="flex justify-end gap-2 pt-2">
          <button @click="showWhitelistModal = false" class="px-4 py-2 text-sm rounded-xl border border-gray-200 hover:bg-gray-50">
            {{ t('common.cancel') }}
          </button>
          <button
            @click="submitWhitelist"
            :disabled="submitting"
            class="px-4 py-2 text-sm rounded-xl bg-black text-white hover:bg-gray-800 disabled:opacity-50"
          >
            {{ t('common.save') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { KeyIcon, ShieldCheckIcon, PlusIcon } from '@heroicons/vue/24/outline'
import {
  listApiKeys,
  createApiKey,
  updateApiKeyStatus,
  deleteApiKey,
  listIpWhitelist,
  createIpWhitelist,
  updateIpWhitelist,
  deleteIpWhitelist
} from '../api/apiAccess'

const { t } = useI18n()

const activeTab = ref('keys')
const apiKeys = ref([])
const whitelist = ref([])
const loadingKeys = ref(false)
const loadingWhitelist = ref(false)
const submitting = ref(false)
const feedback = ref({ type: 'success', message: '' })

const showCreateKeyModal = ref(false)
const createdRawKey = ref('')
const copiedField = ref('')
const keyForm = ref({ name: '', preset: 'never', customDate: '' })

const showWhitelistModal = ref(false)
const whitelistForm = ref({ id: null, cidr: '', remark: '', status: 'ACTIVE' })

const expirationPresets = [
  { value: '7d', labelKey: 'apiAccess.preset7d' },
  { value: '30d', labelKey: 'apiAccess.preset30d' },
  { value: '90d', labelKey: 'apiAccess.preset90d' },
  { value: '365d', labelKey: 'apiAccess.preset365d' },
  { value: 'never', labelKey: 'apiAccess.presetNever' },
  { value: 'custom', labelKey: 'apiAccess.presetCustom' }
]

const subnetPresets = [
  { cidr: '127.0.0.1/32', remark: 'Localhost', labelKey: 'apiAccess.presetLocalhost' },
  { cidr: '192.168.0.0/16', remark: 'LAN 192.168.0.0/16', labelKey: 'apiAccess.presetLan192' },
  { cidr: '172.16.0.0/12', remark: 'Docker 172.16.0.0/12', labelKey: 'apiAccess.presetDocker172' },
  { cidr: '10.0.0.0/8', remark: 'Private 10.0.0.0/8', labelKey: 'apiAccess.presetLan10' }
]

const curlSnippet = computed(() => {
  const origin = window.location.origin
  return `curl -X POST "${origin}/api/notice" \\\n  -H "Authorization: Bearer ${createdRawKey.value}" \\\n  -H "Content-Type: application/json" \\\n  -d '{"title":"Alert","body":"Test message","group":"Alert"}'`
})

const showMessage = (type, message) => {
  feedback.value = { type, message }
}

const fetchKeys = async () => {
  loadingKeys.value = true
  try {
    const res = await listApiKeys()
    apiKeys.value = res.data || []
  } catch (e) {
    showMessage('error', e.msg || t('common.operationFailed'))
  } finally {
    loadingKeys.value = false
  }
}

const fetchWhitelist = async () => {
  loadingWhitelist.value = true
  try {
    const res = await listIpWhitelist()
    whitelist.value = res.data || []
  } catch (e) {
    showMessage('error', e.msg || t('common.operationFailed'))
  } finally {
    loadingWhitelist.value = false
  }
}

const openCreateKeyModal = () => {
  keyForm.value = { name: '', preset: 'never', customDate: '' }
  showCreateKeyModal.value = true
}

const computeExpiresAt = () => {
  const now = Date.now()
  const dayMs = 24 * 60 * 60 * 1000
  switch (keyForm.value.preset) {
    case '7d': return new Date(now + 7 * dayMs).toISOString()
    case '30d': return new Date(now + 30 * dayMs).toISOString()
    case '90d': return new Date(now + 90 * dayMs).toISOString()
    case '365d': return new Date(now + 365 * dayMs).toISOString()
    case 'custom': return keyForm.value.customDate ? new Date(keyForm.value.customDate).toISOString() : null
    default: return null
  }
}

const submitCreateKey = async () => {
  if (!keyForm.value.name.trim()) return
  submitting.value = true
  try {
    const res = await createApiKey({
      name: keyForm.value.name.trim(),
      expiresAt: computeExpiresAt()
    })
    showCreateKeyModal.value = false
    createdRawKey.value = res.data?.apiKey || ''
    await fetchKeys()
  } catch (e) {
    showMessage('error', e.msg || t('common.operationFailed'))
  } finally {
    submitting.value = false
  }
}

const toggleKeyStatus = async (item) => {
  const nextStatus = item.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  try {
    await updateApiKeyStatus({ id: item.id, status: nextStatus })
    showMessage('success', t('common.operationSuccess'))
    await fetchKeys()
  } catch (e) {
    showMessage('error', e.msg || t('common.operationFailed'))
  }
}

const handleDeleteKey = async (item) => {
  if (!window.confirm(t('common.confirmDelete'))) return
  try {
    await deleteApiKey(item.id)
    showMessage('success', t('common.operationSuccess'))
    await fetchKeys()
  } catch (e) {
    showMessage('error', e.msg || t('common.operationFailed'))
  }
}

const openWhitelistModal = (rule = null) => {
  if (rule) {
    whitelistForm.value = { id: rule.id, cidr: rule.cidr, remark: rule.remark || '', status: rule.status }
  } else {
    whitelistForm.value = { id: null, cidr: '', remark: '', status: 'ACTIVE' }
  }
  showWhitelistModal.value = true
}

const applySubnetPreset = (preset) => {
  whitelistForm.value.cidr = preset.cidr
  if (!whitelistForm.value.remark) {
    whitelistForm.value.remark = preset.remark
  }
}

const submitWhitelist = async () => {
  if (!whitelistForm.value.cidr.trim()) return
  submitting.value = true
  try {
    if (whitelistForm.value.id) {
      await updateIpWhitelist(whitelistForm.value)
    } else {
      await createIpWhitelist(whitelistForm.value)
    }
    showWhitelistModal.value = false
    showMessage('success', t('common.operationSuccess'))
    await fetchWhitelist()
  } catch (e) {
    showMessage('error', e.msg || t('common.operationFailed'))
  } finally {
    submitting.value = false
  }
}

const toggleWhitelistStatus = async (rule) => {
  const nextStatus = rule.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  try {
    await updateIpWhitelist({ ...rule, status: nextStatus })
    showMessage('success', t('common.operationSuccess'))
    await fetchWhitelist()
  } catch (e) {
    showMessage('error', e.msg || t('common.operationFailed'))
  }
}

const handleDeleteWhitelist = async (rule) => {
  if (!window.confirm(t('common.confirmDelete'))) return
  try {
    await deleteIpWhitelist(rule.id)
    showMessage('success', t('common.operationSuccess'))
    await fetchWhitelist()
  } catch (e) {
    showMessage('error', e.msg || t('common.operationFailed'))
  }
}

const copyText = async (text, field) => {
  try {
    await navigator.clipboard.writeText(text)
    copiedField.value = field
    setTimeout(() => { copiedField.value = '' }, 2000)
  } catch {
    // ignore clipboard fallback
  }
}

const isExpired = (item) => {
  return item.expiresAt && new Date(item.expiresAt).getTime() <= Date.now()
}

const formatDate = (val) => {
  if (!val) return '-'
  return new Date(val).toLocaleString()
}

onMounted(() => {
  fetchKeys()
  fetchWhitelist()
})
</script>
