import { defineStore } from 'pinia'
import { ref } from 'vue'
import { todoApi } from '@/api/todos'
import type { Todo, TodoFilter, TodoRequest, PageResponse } from '@/types'

export const useTodoStore = defineStore('todo', () => {
  const todos = ref<Todo[]>([])
  const pagination = ref<Omit<PageResponse<Todo>, 'content'>>({
    page: 0,
    size: 20,
    totalElements: 0,
    totalPages: 0,
  })
  const filter = ref<TodoFilter>({ page: 0, size: 20 })
  const loading = ref(false)

  async function fetchTodos() {
    loading.value = true
    try {
      const { data } = await todoApi.findAll(filter.value)
      todos.value = data.content
      pagination.value = {
        page: data.page,
        size: data.size,
        totalElements: data.totalElements,
        totalPages: data.totalPages,
      }
    } finally {
      loading.value = false
    }
  }

  async function createTodo(request: TodoRequest) {
    await todoApi.create(request)
    await fetchTodos()
  }

  async function updateTodo(id: number, request: TodoRequest) {
    await todoApi.update(id, request)
    await fetchTodos()
  }

  async function deleteTodo(id: number) {
    await todoApi.delete(id)
    await fetchTodos()
  }

  async function toggleComplete(id: number) {
    const { data } = await todoApi.toggleComplete(id)
    const index = todos.value.findIndex((t) => t.id === id)
    if (index !== -1) todos.value[index] = data
  }

  function setFilter(newFilter: Partial<TodoFilter>) {
    filter.value = { ...filter.value, ...newFilter, page: 0 }
    fetchTodos()
  }

  function setPage(page: number) {
    filter.value.page = page
    fetchTodos()
  }

  return { todos, pagination, filter, loading, fetchTodos, createTodo, updateTodo, deleteTodo, toggleComplete, setFilter, setPage }
})
