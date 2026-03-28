<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTodoStore } from '@/stores/todo'
import { useAuthStore } from '@/stores/auth'
import TodoItem from '@/components/TodoItem.vue'
import TodoForm from '@/components/TodoForm.vue'
import type { Todo, TodoRequest } from '@/types'

const router = useRouter()
const todoStore = useTodoStore()
const authStore = useAuthStore()

const showForm = ref(false)
const editingTodo = ref<Todo | null>(null)

onMounted(() => todoStore.fetchTodos())

function openCreate() {
  editingTodo.value = null
  showForm.value = true
}

function openEdit(todo: Todo) {
  editingTodo.value = todo
  showForm.value = true
}

function closeForm() {
  showForm.value = false
  editingTodo.value = null
}

async function handleSubmit(data: TodoRequest) {
  if (editingTodo.value) {
    await todoStore.updateTodo(editingTodo.value.id, data)
  } else {
    await todoStore.createTodo(data)
  }
  closeForm()
}

async function handleDelete(id: number) {
  if (confirm('このTODOを削除しますか？')) {
    await todoStore.deleteTodo(id)
  }
}

async function handleLogout() {
  await authStore.logout()
  router.push('/login')
}
</script>

<template>
  <div class="min-h-screen bg-muted">
    <!-- ヘッダー -->
    <header class="bg-card border-b px-4 py-3 flex items-center justify-between">
      <h1 class="text-lg font-bold">TODOリスト</h1>
      <button class="text-sm text-muted-foreground hover:text-foreground" @click="handleLogout">
        ログアウト
      </button>
    </header>

    <main class="max-w-2xl mx-auto px-4 py-6 space-y-4">

      <!-- フィルター -->
      <div class="flex flex-wrap gap-2 bg-card rounded-lg border p-3">
        <select
          class="rounded-md border border-input px-2 py-1 text-sm"
          @change="todoStore.setFilter({ category: ($event.target as HTMLSelectElement).value as any || undefined })"
        >
          <option value="">カテゴリ: すべて</option>
          <option value="WORK">仕事</option>
          <option value="PERSONAL">個人</option>
          <option value="SHOPPING">買い物</option>
          <option value="OTHER">その他</option>
        </select>

        <select
          class="rounded-md border border-input px-2 py-1 text-sm"
          @change="todoStore.setFilter({ priority: ($event.target as HTMLSelectElement).value as any || undefined })"
        >
          <option value="">優先度: すべて</option>
          <option value="HIGH">高</option>
          <option value="MEDIUM">中</option>
          <option value="LOW">低</option>
        </select>

        <select
          class="rounded-md border border-input px-2 py-1 text-sm"
          @change="todoStore.setFilter({ completed: ($event.target as HTMLSelectElement).value === '' ? undefined : ($event.target as HTMLSelectElement).value === 'true' })"
        >
          <option value="">状態: すべて</option>
          <option value="false">未完了</option>
          <option value="true">完了</option>
        </select>

        <button
          class="ml-auto rounded-md bg-primary px-3 py-1 text-sm font-medium text-primary-foreground hover:opacity-90"
          @click="openCreate"
        >
          + 新規作成
        </button>
      </div>

      <!-- フォーム（モーダル風） -->
      <div v-if="showForm" class="bg-card rounded-lg border p-4">
        <h2 class="font-semibold mb-4">{{ editingTodo ? 'TODOを編集' : 'TODOを作成' }}</h2>
        <TodoForm :todo="editingTodo" @submit="handleSubmit" @cancel="closeForm" />
      </div>

      <!-- ローディング -->
      <div v-if="todoStore.loading" class="text-center py-8 text-muted-foreground">読み込み中...</div>

      <!-- TODO一覧 -->
      <template v-else>
        <div v-if="todoStore.todos.length === 0" class="text-center py-12 text-muted-foreground">
          TODOがありません
        </div>
        <div v-else class="space-y-2">
          <TodoItem
            v-for="todo in todoStore.todos"
            :key="todo.id"
            :todo="todo"
            @toggle="todoStore.toggleComplete"
            @edit="openEdit"
            @delete="handleDelete"
          />
        </div>

        <!-- ページネーション -->
        <div v-if="todoStore.pagination.totalPages > 1" class="flex justify-center gap-1">
          <button
            v-for="p in todoStore.pagination.totalPages"
            :key="p"
            class="rounded-md px-3 py-1 text-sm border"
            :class="p - 1 === todoStore.pagination.page ? 'bg-primary text-primary-foreground border-primary' : 'bg-card hover:bg-accent'"
            @click="todoStore.setPage(p - 1)"
          >
            {{ p }}
          </button>
        </div>
      </template>
    </main>
  </div>
</template>
