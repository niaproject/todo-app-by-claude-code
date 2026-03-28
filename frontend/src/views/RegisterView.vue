<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function handleRegister() {
  error.value = ''
  loading.value = true
  try {
    await auth.register(email.value, password.value)
    router.push('/')
  } catch (e: any) {
    error.value = e.response?.status === 409
      ? 'このメールアドレスはすでに使用されています'
      : '登録に失敗しました'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-muted">
    <div class="w-full max-w-sm bg-card rounded-lg shadow p-8 space-y-6">
      <h1 class="text-2xl font-bold text-center">新規登録</h1>

      <form class="space-y-4" @submit.prevent="handleRegister">
        <div class="space-y-1">
          <label class="text-sm font-medium">メールアドレス</label>
          <input
            v-model="email"
            type="email"
            required
            class="w-full rounded-md border border-input px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-ring"
          />
        </div>

        <div class="space-y-1">
          <label class="text-sm font-medium">パスワード（8文字以上）</label>
          <input
            v-model="password"
            type="password"
            required
            minlength="8"
            class="w-full rounded-md border border-input px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-ring"
          />
        </div>

        <p v-if="error" class="text-sm text-destructive">{{ error }}</p>

        <button
          type="submit"
          :disabled="loading"
          class="w-full rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:opacity-90 disabled:opacity-50"
        >
          {{ loading ? '登録中...' : '登録する' }}
        </button>
      </form>

      <p class="text-center text-sm text-muted-foreground">
        すでにアカウントをお持ちの方は
        <RouterLink to="/login" class="text-primary underline">ログイン</RouterLink>
      </p>
    </div>
  </div>
</template>
