<script setup lang="ts">
import { ref, watch } from 'vue'
import type { Todo, TodoRequest } from '@/types'

const props = defineProps<{ todo?: Todo | null }>()
const emit = defineEmits<{
  submit: [data: TodoRequest]
  cancel: []
}>()

const form = ref<TodoRequest>(emptyForm())

function emptyForm(): TodoRequest {
  return { title: '', description: '', category: 'OTHER', priority: 'MEDIUM', dueDate: undefined, tagNames: [] }
}

watch(() => props.todo, (todo) => {
  if (todo) {
    form.value = {
      title: todo.title,
      description: todo.description ?? '',
      category: todo.category,
      priority: todo.priority,
      dueDate: todo.dueDate ?? undefined,
      tagNames: [...todo.tags],
    }
  } else {
    form.value = emptyForm()
  }
}, { immediate: true })

const tagInput = ref('')

function addTag() {
  const name = tagInput.value.trim()
  if (name && !form.value.tagNames?.includes(name)) {
    form.value.tagNames = [...(form.value.tagNames ?? []), name]
  }
  tagInput.value = ''
}

function removeTag(tag: string) {
  form.value.tagNames = form.value.tagNames?.filter((t) => t !== tag)
}

function handleSubmit() {
  emit('submit', { ...form.value })
}
</script>

<template>
  <form class="space-y-4" @submit.prevent="handleSubmit">
    <div class="space-y-1">
      <label class="text-sm font-medium">タイトル <span class="text-destructive">*</span></label>
      <input
        v-model="form.title"
        type="text"
        required
        class="w-full rounded-md border border-input px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-ring"
      />
    </div>

    <div class="space-y-1">
      <label class="text-sm font-medium">説明</label>
      <textarea
        v-model="form.description"
        rows="3"
        class="w-full rounded-md border border-input px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-ring resize-none"
      />
    </div>

    <div class="grid grid-cols-2 gap-4">
      <div class="space-y-1">
        <label class="text-sm font-medium">カテゴリ</label>
        <select v-model="form.category" class="w-full rounded-md border border-input px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-ring">
          <option value="WORK">仕事</option>
          <option value="PERSONAL">個人</option>
          <option value="SHOPPING">買い物</option>
          <option value="OTHER">その他</option>
        </select>
      </div>

      <div class="space-y-1">
        <label class="text-sm font-medium">優先度</label>
        <select v-model="form.priority" class="w-full rounded-md border border-input px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-ring">
          <option value="HIGH">高</option>
          <option value="MEDIUM">中</option>
          <option value="LOW">低</option>
        </select>
      </div>
    </div>

    <div class="space-y-1">
      <label class="text-sm font-medium">期限</label>
      <input
        v-model="form.dueDate"
        type="date"
        class="w-full rounded-md border border-input px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-ring"
      />
    </div>

    <div class="space-y-1">
      <label class="text-sm font-medium">タグ</label>
      <div class="flex gap-2">
        <input
          v-model="tagInput"
          type="text"
          placeholder="タグを入力して Enter"
          class="flex-1 rounded-md border border-input px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-ring"
          @keydown.enter.prevent="addTag"
        />
        <button type="button" class="rounded-md border px-3 py-2 text-sm hover:bg-accent" @click="addTag">追加</button>
      </div>
      <div v-if="form.tagNames?.length" class="flex flex-wrap gap-1 mt-1">
        <span
          v-for="tag in form.tagNames"
          :key="tag"
          class="inline-flex items-center gap-1 rounded-full bg-secondary px-2 py-0.5 text-xs"
        >
          {{ tag }}
          <button type="button" class="text-muted-foreground hover:text-foreground" @click="removeTag(tag)">×</button>
        </span>
      </div>
    </div>

    <div class="flex justify-end gap-2 pt-2">
      <button type="button" class="rounded-md border px-4 py-2 text-sm hover:bg-accent" @click="emit('cancel')">
        キャンセル
      </button>
      <button type="submit" class="rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:opacity-90">
        {{ todo ? '更新' : '作成' }}
      </button>
    </div>
  </form>
</template>
