import React from 'react'

function TaskCard({ task, onEdit, onDelete, provided, snapshot }) {
  return (
    <div
      className={`task-card ${snapshot.isDragging ? 'dragging' : ''}`}
      ref={provided.innerRef}
      {...provided.draggableProps}
      {...provided.dragHandleProps}
    >
      <div className="task-title">{task.title}</div>
      {task.description && <div className="task-desc">{task.description}</div>}
      <div className="task-meta">
        {task.priority && <span className={`pill ${task.priority?.toLowerCase()}`}>{task.priority}</span>}
        {task.dueDate && <span className="due">Due: {task.dueDate}</span>}
      </div>
      <div className="task-actions">
        <button onClick={() => onEdit(task)}>Edit</button>
        <button className="danger" onClick={() => onDelete(task.id)}>Delete</button>
      </div>
    </div>
  )
}

export default TaskCard
