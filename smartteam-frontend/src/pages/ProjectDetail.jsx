import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../api/axios';
import styles from '../styles/ProjectDetail.module.css';

export default function ProjectDetail() {
  const { projectId } = useParams();
  const navigate = useNavigate();
  const [project, setProject] = useState(null);
  const [tasks, setTasks] = useState([]);
  const [showCreateTask, setShowCreateTask] = useState(false);
  const [teamMembers, setTeamMembers] = useState([]);
  const [sortBy, setSortBy] = useState('priority');
  const [newTask, setNewTask] = useState({ 
    title: '', 
    description: '', 
    assignedToId: '', 
    priority: 'MEDIUM', 
    deadline: '' 
  });

  useEffect(() => {
    loadProject();
    loadTasks();
  }, [projectId]);

  const loadProject = async () => {
    try {
      const { data } = await api.get(`/projects/${projectId}`);
      setProject(data);
      const teamData = await api.get(`/teams/${data.teamId}`);
      setTeamMembers(teamData.data.members.filter(m => m.status === 'ACCEPTED'));
    } catch (err) {
      console.error('Failed to load project');
    }
  };

  const loadTasks = async () => {
    try {
      const { data } = await api.get(`/tasks/project/${projectId}`);
      setTasks(data);
    } catch (err) {
      console.error('Failed to load tasks');
    }
  };

  const createTask = async (e) => {
    e.preventDefault();
    try {
      await api.post('/tasks', { ...newTask, projectId });
      alert('Task created successfully');
      setNewTask({ title: '', description: '', assignedToId: '', priority: 'MEDIUM', deadline: '' });
      setShowCreateTask(false);
      loadTasks();
    } catch (err) {
      alert('Failed to create task');
    }
  };

  const updateTaskStatus = async (taskId, status) => {
    try {
      await api.patch(`/tasks/${taskId}/status?status=${status}`);
      loadTasks();
    } catch (err) {
      alert('Failed to update task status');
    }
  };

  const sortTasks = (tasksArray) => {
    return [...tasksArray].sort((a, b) => {
      if (sortBy === 'priority') {
        const priorityOrder = { URGENT: 0, HIGH: 1, MEDIUM: 2, LOW: 3 };
        return priorityOrder[a.priority] - priorityOrder[b.priority];
      } else if (sortBy === 'deadline') {
        if (!a.deadline) return 1;
        if (!b.deadline) return -1;
        return new Date(a.deadline) - new Date(b.deadline);
      }
      return 0;
    });
  };

  if (!project) return <div>Loading...</div>;

  const user = JSON.parse(localStorage.getItem('user'));
  const isTeamLead = project.teamLead.id === user.id;

  return (
    <div className={styles.projectDetail}>
      <button onClick={() => navigate('/projects')} className={styles.backBtn}>
        Back to Projects
      </button>
      
      <div className={styles.projectHeader}>
        <h1 className={styles.projectName}>{project.name}</h1>
        <p>{project.description}</p>
        
        <div className={styles.projectMeta}>
          <div>
            <strong>Team Lead:</strong> {project.teamLead.name}
          </div>
          <div>
            <strong>Status:</strong> 
            <span className={`${styles.statusBadge} ${project.status === 'ACTIVE' ? styles.statusActive : styles.statusCompleted}`}>
              {project.status}
            </span>
          </div>
          <div>
            <strong>Progress:</strong> {project.completedTasks}/{project.totalTasks} tasks
          </div>
        </div>

        <div className={styles.progressBar}>
          <div className={styles.progressBarBg}>
            <div 
              className={styles.progressBarFill} 
              style={{ width: `${project.totalTasks > 0 ? (project.completedTasks / project.totalTasks * 100) : 0}%` }}
            ></div>
          </div>
        </div>

        {isTeamLead && (
          <button 
            onClick={() => setShowCreateTask(!showCreateTask)} 
            className={styles.createTaskBtn}
          >
            {showCreateTask ? 'Cancel' : 'Create Task'}
          </button>
        )}
      </div>

      {showCreateTask && (
        <form onSubmit={createTask} className={styles.taskForm}>
          <h3>New Task</h3>
          <input 
            type="text" 
            placeholder="Task Title" 
            value={newTask.title} 
            onChange={(e) => setNewTask({...newTask, title: e.target.value})} 
            className={styles.formInput}
            required 
          />
          <textarea 
            placeholder="Description" 
            value={newTask.description} 
            onChange={(e) => setNewTask({...newTask, description: e.target.value})} 
            className={styles.formTextarea}
          />
          
          <select 
            value={newTask.assignedToId} 
            onChange={(e) => setNewTask({...newTask, assignedToId: e.target.value})} 
            className={styles.formSelect}
          >
            <option value="">Assign to...</option>
            {teamMembers.map(m => (
              <option key={m.user.id} value={m.user.id}>{m.user.name}</option>
            ))}
          </select>

          <select 
            value={newTask.priority} 
            onChange={(e) => setNewTask({...newTask, priority: e.target.value})} 
            className={styles.formSelect}
          >
            <option value="LOW">Low Priority</option>
            <option value="MEDIUM">Medium Priority</option>
            <option value="HIGH">High Priority</option>
            <option value="URGENT">Urgent</option>
          </select>

          <input 
            type="datetime-local" 
            value={newTask.deadline} 
            onChange={(e) => setNewTask({...newTask, deadline: e.target.value})} 
            className={styles.formInput}
          />
          
          <button type="submit" className={styles.submitBtn}>
            Create Task
          </button>
        </form>
      )}

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '30px' }}>
        <h2>Tasks Board</h2>
        <div>
          <label style={{ marginRight: '10px' }}>Sort by:</label>
          <select 
            value={sortBy} 
            onChange={(e) => setSortBy(e.target.value)}
            style={{ padding: '8px', border: '2px solid #e0e0e0', borderRadius: '6px' }}
          >
            <option value="priority">Priority</option>
            <option value="deadline">Deadline</option>
          </select>
        </div>
      </div>
      
      <div className={styles.kanbanBoard}>
        <div className={styles.kanbanColumn}>
          <h3 className={`${styles.columnHeader} ${styles.todoHeader}`}>TODO</h3>
          {sortTasks(tasks.filter(t => t.status === 'TODO')).map(task => (
            <TaskCard key={task.id} task={task} onStatusChange={updateTaskStatus} />
          ))}
        </div>
        
        <div className={styles.kanbanColumn}>
          <h3 className={`${styles.columnHeader} ${styles.inProgressHeader}`}>IN PROGRESS</h3>
          {sortTasks(tasks.filter(t => t.status === 'IN_PROGRESS')).map(task => (
            <TaskCard key={task.id} task={task} onStatusChange={updateTaskStatus} />
          ))}
        </div>
        
        <div className={styles.kanbanColumn}>
          <h3 className={`${styles.columnHeader} ${styles.doneHeader}`}>DONE</h3>
          {sortTasks(tasks.filter(t => t.status === 'DONE')).map(task => (
            <TaskCard key={task.id} task={task} onStatusChange={updateTaskStatus} />
          ))}
        </div>
      </div>
    </div>
  );
}

function TaskCard({ task, onStatusChange }) {
  const priorityColors = { 
    LOW: '#28a745', 
    MEDIUM: '#ffc107', 
    HIGH: '#fd7e14', 
    URGENT: '#dc3545' 
  };
  
  return (
    <div className="task-card" style={{
      background: 'white',
      padding: '18px',
      borderRadius: '10px',
      marginBottom: '12px',
      boxShadow: '0 2px 6px rgba(0,0,0,0.1)',
      transition: 'all 0.3s'
    }}>
      <h4 style={{ fontSize: '16px', fontWeight: 'bold', marginBottom: '8px' }}>
        {task.title}
      </h4>
      <p style={{ fontSize: '14px', color: '#666', marginBottom: '12px' }}>
        {task.description}
      </p>
      <p style={{ fontSize: '13px', margin: '6px 0' }}>
        <strong>Assigned to:</strong> {task.assignedTo?.name || 'Unassigned'}
      </p>
      <p style={{ fontSize: '13px', margin: '6px 0' }}>
        <strong>Priority:</strong> 
        <span style={{ 
          padding: '4px 10px', 
          backgroundColor: priorityColors[task.priority], 
          color: 'white', 
          borderRadius: '12px', 
          fontSize: '11px',
          marginLeft: '8px'
        }}>
          {task.priority}
        </span>
      </p>
      {task.deadline && (
        <p style={{ fontSize: '13px', margin: '6px 0' }}>
          <strong>Deadline:</strong> {new Date(task.deadline).toLocaleDateString()}
        </p>
      )}
      
      <select 
        value={task.status} 
        onChange={(e) => onStatusChange(task.id, e.target.value)} 
        style={{
          width: '100%',
          padding: '10px',
          marginTop: '12px',
          border: '2px solid #e0e0e0',
          borderRadius: '6px',
          fontSize: '14px'
        }}
      >
        <option value="TODO">TODO</option>
        <option value="IN_PROGRESS">IN PROGRESS</option>
        <option value="DONE">DONE</option>
      </select>
    </div>
  );
}