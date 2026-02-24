import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import {
  FaArrowLeft,
  FaProjectDiagram,
  FaSearch,
  FaUsers,
  FaUserTie,
  FaTasks,
  FaFilter
} from 'react-icons/fa';
import api from '../api/axios';
import styles from '../styles/Projects.module.css';

export default function Projects() {
  const [projects, setProjects] = useState([]);
  const [filteredProjects, setFilteredProjects] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    loadProjects();
  }, []);

  useEffect(() => {
    let filtered = projects;

    if (statusFilter !== 'ALL') {
      filtered = filtered.filter(project => project.status === statusFilter);
    }

    if (searchTerm.trim() !== '') {
      filtered = filtered.filter(project =>
        project.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        project.description?.toLowerCase().includes(searchTerm.toLowerCase()) ||
        project.teamName?.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }

    setFilteredProjects(filtered);
  }, [searchTerm, statusFilter, projects]);

  const loadProjects = async () => {
    try {
      const { data } = await api.get('/projects/my');
      setProjects(data);
      setFilteredProjects(data);
    } catch (err) {
      console.error('Failed to load projects:', err);
      toast.error('Не удалось загрузить проекты');
    } finally {
      setLoading(false);
    }
  };

  const openProject = (projectId) => {
    navigate(`/projects/${projectId}`);
  };

  const getStatusBadgeClass = (status) => {
    switch (status) {
      case 'ACTIVE':
        return styles.active;
      case 'COMPLETED':
        return styles.completed;
      case 'ON_HOLD':
        return styles.onHold;
      default:
        return '';
    }
  };

  const getStatusLabel = (status) => {
    switch (status) {
      case 'ACTIVE':
        return 'Активный';
      case 'COMPLETED':
        return 'Завершён';
      case 'ON_HOLD':
        return 'Приостановлен';
      default:
        return status;
    }
  };

  const calculateProgress = (completedTasks, totalTasks) => {
    if (totalTasks === 0) return 0;
    return Math.round((completedTasks / totalTasks) * 100);
  };

  return (
    <div className={styles.projectsContainer}>
      <header className={styles.header}>
        <div className={styles.titleSection}>
          <h1>Мои проекты</h1>
          <p>Просмотр и управление проектами</p>
        </div>
        <button onClick={() => navigate('/dashboard')} className={styles.backBtn}>
          <FaArrowLeft />
          Назад
        </button>
      </header>

      <div className={styles.filtersBar}>
        <div className={styles.filtersContent}>
          <div className={styles.searchWrapper}>
            <FaSearch className={styles.searchIcon} />
            <input
              type="text"
              placeholder="Поиск проектов по названию, описанию или команде..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className={styles.searchInput}
            />
          </div>
          <div className={styles.filterGroup}>
            <button
              onClick={() => setStatusFilter('ALL')}
              className={`${styles.filterButton} ${statusFilter === 'ALL' ? styles.active : ''}`}
            >
              <FaFilter />
              Все
            </button>
            <button
              onClick={() => setStatusFilter('ACTIVE')}
              className={`${styles.filterButton} ${statusFilter === 'ACTIVE' ? styles.active : ''}`}
            >
              Активные
            </button>
            <button
              onClick={() => setStatusFilter('COMPLETED')}
              className={`${styles.filterButton} ${statusFilter === 'COMPLETED' ? styles.active : ''}`}
            >
              Завершённые
            </button>
            <button
              onClick={() => setStatusFilter('ON_HOLD')}
              className={`${styles.filterButton} ${statusFilter === 'ON_HOLD' ? styles.active : ''}`}
            >
              Приостановлены
            </button>
          </div>
        </div>
      </div>

      {loading ? (
        <div className={styles.emptyState}>
          <div className={styles.emptyIcon}>
            <FaProjectDiagram />
          </div>
          <h3>Загрузка проектов...</h3>
        </div>
      ) : filteredProjects.length > 0 ? (
        <div className={styles.projectsGrid}>
          {filteredProjects.map(project => (
            <div
              key={project.id}
              onClick={() => openProject(project.id)}
              className={styles.projectCard}
            >
              <div className={styles.projectHeader}>
                <div style={{ display: 'flex', alignItems: 'flex-start', flex: 1 }}>
                  <div className={styles.projectIcon}>
                    <FaProjectDiagram />
                  </div>
                  <div className={styles.projectContent}>
                    <h3 className={styles.projectName}>{project.name}</h3>
                  </div>
                </div>
                <span className={`${styles.statusBadge} ${getStatusBadgeClass(project.status)}`}>
                  {getStatusLabel(project.status)}
                </span>
              </div>

              <p className={styles.projectDescription}>
                {project.description || 'Нет описания'}
              </p>

              <div className={styles.projectInfo}>
                <div className={styles.infoRow}>
                  <FaUsers />
                  <span>Команда: {project.teamName || 'Не указана'}</span>
                </div>
                <div className={styles.infoRow}>
                  <FaUserTie />
                  <span>Тимлид: {project.teamLead?.name || 'Не назначен'}</span>
                </div>
                <div className={styles.infoRow}>
                  <FaTasks />
                  <span>
                    Задачи: {project.completedTasks || 0} / {project.totalTasks || 0}
                  </span>
                </div>
              </div>

              <div className={styles.progressSection}>
                <div className={styles.progressHeader}>
                  <span className={styles.progressLabel}>Прогресс</span>
                  <span className={styles.progressPercentage}>
                    {calculateProgress(project.completedTasks || 0, project.totalTasks || 0)}%
                  </span>
                </div>
                <div className={styles.progressBar}>
                  <div
                    className={styles.progressFill}
                    style={{
                      width: `${calculateProgress(project.completedTasks || 0, project.totalTasks || 0)}%`
                    }}
                  />
                </div>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className={styles.emptyState}>
          <div className={styles.emptyIcon}>
            <FaProjectDiagram />
          </div>
          <h3>
            {searchTerm || statusFilter !== 'ALL'
              ? 'Проекты не найдены'
              : 'У вас пока нет проектов'}
          </h3>
          <p>
            {searchTerm || statusFilter !== 'ALL'
              ? 'Попробуйте изменить фильтры или поисковый запрос'
              : 'Проекты появятся, когда вы присоединитесь к команде'}
          </p>
        </div>
      )}
    </div>
  );
}
