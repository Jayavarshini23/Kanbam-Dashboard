import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
})

export const fetchColumns = () => api.get('/columns').then(r => r.data)
export const createColumn = (data) => api.post('/columns', data).then(r => r.data)
export const updateColumn = (id, data) => api.patch(`/columns/${id}`, data).then(r => r.data)
export const deleteColumn = (id) => api.delete(`/columns/${id}`)
export const reorderColumns = (orderedIds) => api.post('/columns/reorder', { orderedIds })

export const createTask = (data) => api.post('/tasks', data).then(r => r.data)
export const updateTask = (id, data) => api.patch(`/tasks/${id}`, data).then(r => r.data)
export const deleteTask = (id) => api.delete(`/tasks/${id}`)
export const moveTask = (taskId, toColumnId, toPosition) => api.post('/tasks/move', { taskId, toColumnId, toPosition }).then(r => r.data)

export default api
