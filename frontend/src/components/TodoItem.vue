<script setup lang="ts">
import { computed } from 'vue'
import type { Todo } from '@/types'

const props = defineProps<{ todo: Todo }>()
const emit = defineEmits<{
  toggle: [id: number]
  edit: [todo: Todo]
  delete: [id: number]
}>()

const isOverdue = computed(() =>
  !props.todo.completed && props.todo.dueDate && props.todo.dueDate < new Date().toISOString().slice(0, 10)
)

const priorityClass: Record<string, string> = {
  HIGH: 'bg-red-100 text-red-700',
  MEDIUM: 'bg-yellow-100 text-yellow-700',
  LOW: 'bg-green-100 text-green-700',
}

const priorityLabel: Record<string, string> = {
  HIGH: '高',
  MEDIUM: '中',
  LOW: '低',
}

const categoryLabel: Record<string, string> = {
  WORK: '仕事',
  PERSONAL: '個人',
  SHOPPING: '買い物',
  OTHER: 'その他',
}
</script>

<template>
  <div
    class="flex items-start gap-3 rounded-lg border bg-card p-4 transition-opacity"
    :class="{ 'opacity-60': todo.completed, 'border-red-300': isOverdue }"
  >
    <!-- 完了チェックボックス -->
    <input
      type="checkbox"
      :checked="todo.completed"
      class="mt-1 h-4 w-4 cursor-pointer rounded border-input text-primary"
      @change="emit('toggle', todo.id)"
    />

    <div class="flex-1 min-w-0 space-y-1">
      <div class="flex items-center gap-2 flex-wrap">
        <span class="font-medium" :class="{ 'line-through text-muted-foreground': todo.completed }">
          {{ todo.title }}
        </span>
        <span class="rounded-full px-2 py-0.5 text-xs" :class="priorityClass[todo.priority]">
          {{ priorityLabel[todo.priority] }}
        </span>
        <span class="rounded-full bg-secondary px-2 py-0.5 text-xs text-secondary-foreground">
          {{ categoryLabel[todo.category] }}
        </span>
      </div>

      <p v-if="todo.description" class="text-sm text-muted-foreground line-clamp-2">{{ todo.description }}</p>

      <div class="flex items-center gap-3 text-xs text-muted-foreground flex-wrap">
        <span v-if="todo.dueDate" :class="{ 'text-red-600 font-medium': isOverdue }">
          期限: {{ todo.dueDate }}
        </span>
        <span
          v-for="tag in todo.tags"
          :key="tag"
          class="rounded-full bg-accent px-2 py-0.5"
        >
          {{ tag }}
        </span>
      </div>
    </div>

    <div class="flex gap-1 shrink-0">
      <button
        class="rounded-md p-1.5 text-muted-foreground hover:bg-accent hover:text-foreground"
        @click="emit('edit', todo)"
      >
        編集
      </button>
      <button
        class="rounded-md p-1.5 text-muted-foreground hover:bg-destructive/10 hover:text-destructive"
        @click="emit('delete', todo.id)"
      >
        削除
      </button>
    </div>
  </div>
</template>
