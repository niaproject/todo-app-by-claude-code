export type TodoCategory = 'WORK' | 'PERSONAL' | 'SHOPPING' | 'OTHER'
export type TodoPriority = 'HIGH' | 'MEDIUM' | 'LOW'

export interface Todo {
  id: number
  title: string
  description: string | null
  completed: boolean
  category: TodoCategory
  priority: TodoPriority
  dueDate: string | null
  tags: string[]
  createdAt: string
  updatedAt: string
}

export interface TodoRequest {
  title: string
  description?: string
  category?: TodoCategory
  priority?: TodoPriority
  dueDate?: string
  tagNames?: string[]
}

export interface TodoFilter {
  category?: TodoCategory
  priority?: TodoPriority
  completed?: boolean
  tagId?: number
  page: number
  size: number
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
}
