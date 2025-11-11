import React, { useEffect, useState } from 'react'
import { DragDropContext, Droppable, Draggable } from '@hello-pangea/dnd'
import {
  fetchColumns,
  createColumn,
  deleteColumn,
  reorderColumns,
  createTask,
  updateTask,
  deleteTask,
  moveTask,
} from '../api'
import TaskCard from './TaskCard'
import './kanban.css'

function KanbanBoard() {
  const [columns, setColumns] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = async () => {
    try {
      setLoading(true)
      const data = await fetchColumns()
      setColumns(data)
    } catch (e) {
      setError('Failed to load columns')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const handleAddColumn = async () => {
    const name = window.prompt('Column name?')
    if (!name) return
    const position = columns.length
    const created = await createColumn({ name, position })
    setColumns([...columns, { ...created, tasks: [] }])
  }

  const handleDeleteColumn = async (id) => {
    if (!window.confirm('Delete this column?')) return
    await deleteColumn(id)
    setColumns(columns.filter(c => c.id !== id))
  }

  const handleAddTask = async (columnId) => {
    const title = window.prompt('Task title?')
    if (!title) return
    const col = columns.find(c => c.id === columnId)
    const created = await createTask({ title, description: '', priority: 'MEDIUM', column: { id: columnId } })
    const updated = columns.map(c => c.id === columnId ? { ...c, tasks: [...(c.tasks||[]), created] } : c)
    setColumns(updated)
  }

  const handleEditTask = async (task) => {
    const title = window.prompt('Edit title', task.title)
    if (!title) return
    const updatedTask = await updateTask(task.id, { title })
    setColumns(columns.map(c => ({
      ...c,
      tasks: (c.tasks||[]).map(t => t.id === task.id ? { ...t, ...updatedTask } : t)
    })))
  }

  const handleDeleteTask = async (taskId) => {
    if (!window.confirm('Delete this task?')) return
    await deleteTask(taskId)
    setColumns(columns.map(c => ({ ...c, tasks: (c.tasks||[]).filter(t => t.id !== taskId) })))
  }

  const onDragEnd = async (result) => {
    const { destination, source, draggableId } = result
    if (!destination) return
    const fromColIdx = parseInt(source.droppableId, 10)
    const toColIdx = parseInt(destination.droppableId, 10)
    if (fromColIdx === toColIdx && source.index === destination.index) return

    const fromColumn = columns[fromColIdx]
    const toColumn = columns[toColIdx]

    const taskIndex = source.index
    const task = fromColumn.tasks[taskIndex]

    // optimistic update
    const next = structuredClone(columns)
    next[fromColIdx].tasks.splice(taskIndex, 1)
    next[toColIdx].tasks.splice(destination.index, 0, task)
    setColumns(next)

    try {
      await moveTask(task.id, toColumn.id, destination.index)
    } catch (e) {
      await load() // fallback reload
    }
  }

  if (loading) return <div className="page">Loading...</div>
  if (error) return <div className="page error">{error}</div>

  return (
    <div className="page">
      <div className="toolbar">
        <h1>Kanban Dashboard</h1>
        <button onClick={handleAddColumn}>Add Column</button>
      </div>
      <DragDropContext onDragEnd={onDragEnd}>
        <div className="board">
          {columns.map((col, colIdx) => (
            <Droppable droppableId={String(colIdx)} key={col.id}>
              {(provided, snapshot) => (
                <div className={`column ${snapshot.isDraggingOver ? 'drag-over' : ''}`} ref={provided.innerRef} {...provided.droppableProps}>
                  <div className="column-head">
                    <h2>{col.name}</h2>
                    <div className="spacer" />
                    <button className="small" onClick={() => handleAddTask(col.id)}>+ Task</button>
                    <button className="small danger" onClick={() => handleDeleteColumn(col.id)}>Delete</button>
                  </div>
                  <div className="tasks">
                    {(col.tasks || []).map((task, idx) => (
                      <Draggable draggableId={String(task.id)} index={idx} key={task.id}>
                        {(prov, snap) => (
                          <TaskCard
                            task={task}
                            onEdit={handleEditTask}
                            onDelete={handleDeleteTask}
                            provided={prov}
                            snapshot={snap}
                          />
                        )}
                      </Draggable>
                    ))}
                    {provided.placeholder}
                  </div>
                </div>
              )}
            </Droppable>
          ))}
        </div>
      </DragDropContext>
    </div>
  )
}

export default KanbanBoard
