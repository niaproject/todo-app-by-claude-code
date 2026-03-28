import { apiClient } from './client'
import type { PageResponse, Todo, TodoFilter, TodoRequest } from '@/types'

export const todoApi = {
  findAll: (filter: TodoFilter) =>
    apiClient.get<PageResponse<Todo>>('/todos', { params: filter }),

  findById: (id: number) =>
    apiClient.get<Todo>(`/todos/${id}`),

  create: (data: TodoRequest) =>
    apiClient.post<Todo>('/todos', data),

  update: (id: number, data: TodoRequest) =>
    apiClient.put<Todo>(`/todos/${id}`, data),

  delete: (id: number) =>
    apiClient.delete(`/todos/${id}`),

  toggleComplete: (id: number) =>
    apiClient.patch<Todo>(`/todos/${id}/complete`),
}
