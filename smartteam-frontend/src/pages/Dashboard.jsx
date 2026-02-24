import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import {
  FaBell,
  FaSignOutAlt,
  FaUsers,
  FaProjectDiagram,
  FaUserShield,
  FaUserFriends,
  FaTasks,
  FaCheckCircle,
  FaCalendarAlt,
  FaRocket,
  FaChartLine
} from 'react-icons/fa';
import api from '../api/axios';
import styles from '../styles/Dashboard.module.css';

export default function Dashboard() {
  const [user, setUser] = useState(null);
  const [stats, setStats] = useState(null);
  const [notifCount, setNotifCount] = useState(0);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    const userData = JSON.parse(localStorage.getItem('user'));
    setUser(userData);

    loadNotifications();

    if (userData?.role === 'ADMIN') {
      loadAdminStats();
    } else {
      setLoading(false);
    }
  }, []);

  const loadNotifications = async () => {
    try {
      const { data } = await api.get('/notifications/count');
      setNotifCount(data);
    } catch (err) {
      console.error('Failed to load notifications');
    }
  };

  const loadAdminStats = async () => {
    try {
      const { data } = await api.get('/admin/stats');
      setStats(data);
    } catch (err) {
      console.error('Failed to load stats');
      toast.error('Не удалось загрузить статистику');
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.clear();
    toast.info('Вы вышли из системы');
    setTimeout(() => navigate('/login'), 500);
  };

  const getGreeting = () => {
    const hour = new Date().getHours();
    if (hour < 12) return 'Доброе утро';
    if (hour < 18) return 'Добрый день';
    return 'Добрый вечер';
  };

  return (
    <div className={styles.dashboard}>
      <header className={styles.header}>
        <div className={styles.titleSection}>
          <h1>SmartTeam Dashboard</h1>
          <p>Добро пожаловать в систему управления командами</p>
        </div>
        <div className={styles.headerActions}>
          <button
            onClick={() => navigate('/notifications')}
            className={styles.notificationBtn}
            title="Уведомления"
          >
            <FaBell />
            {notifCount > 0 && (
              <span className={styles.notificationBadge}>{notifCount}</span>
            )}
          </button>
          <button onClick={handleLogout} className={styles.logoutBtn}>
            <FaSignOutAlt />
            Выход
          </button>
        </div>
      </header>

      <div className={styles.welcomeCard}>
        <h2>{getGreeting()}, {user?.name}!</h2>
        <p>
          Роль: <span className={styles.roleBadge}>{user?.role === 'ADMIN' ? 'Администратор' : 'Пользователь'}</span>
        </p>
      </div>

      <section className={styles.quickActions}>
        <h2 className={styles.sectionTitle}>
          <FaRocket />
          Быстрые действия
        </h2>
        <div className={styles.actionsGrid}>
          <div
            onClick={() => navigate('/teams')}
            className={styles.actionCard}
          >
            <div className={`${styles.actionIcon} ${styles.teams}`}>
              <FaUsers />
            </div>
            <div className={styles.actionContent}>
              <h3>Мои команды</h3>
              <p>Управление командами и участниками</p>
            </div>
          </div>

          <div
            onClick={() => navigate('/projects')}
            className={styles.actionCard}
          >
            <div className={`${styles.actionIcon} ${styles.projects}`}>
              <FaProjectDiagram />
            </div>
            <div className={styles.actionContent}>
              <h3>Мои проекты</h3>
              <p>Просмотр и управление проектами</p>
            </div>
          </div>

          {user?.role === 'ADMIN' && (
            <div
              onClick={() => navigate('/admin')}
              className={styles.actionCard}
            >
              <div className={`${styles.actionIcon} ${styles.admin}`}>
                <FaUserShield />
              </div>
              <div className={styles.actionContent}>
                <h3>Админ панель</h3>
                <p>Управление системой и пользователями</p>
              </div>
            </div>
          )}
        </div>
      </section>

      {stats && (
        <section className={styles.statsSection}>
          <h2 className={styles.sectionTitle}>
            <FaChartLine />
            Статистика системы
          </h2>
          <div className={styles.statsGrid}>
            <StatCard
              icon={<FaUserFriends />}
              label="Всего пользователей"
              value={stats.totalUsers}
              type="users"
            />
            <StatCard
              icon={<FaUserShield />}
              label="Администраторы"
              value={stats.adminUsers}
              type="admins"
            />
            <StatCard
              icon={<FaUsers />}
              label="Команды"
              value={stats.totalTeams}
              type="teams"
            />
            <StatCard
              icon={<FaProjectDiagram />}
              label="Всего проектов"
              value={stats.totalProjects}
              type="projects"
            />
            <StatCard
              icon={<FaRocket />}
              label="Активные проекты"
              value={stats.activeProjects}
              type="projects"
            />
            <StatCard
              icon={<FaTasks />}
              label="Всего задач"
              value={stats.totalTasks}
              type="tasks"
            />
            <StatCard
              icon={<FaCheckCircle />}
              label="Выполнено задач"
              value={stats.doneTasks}
              type="completed"
            />
            <StatCard
              icon={<FaCalendarAlt />}
              label="Встречи"
              value={stats.totalMeetings}
              type="meetings"
            />
          </div>
        </section>
      )}

      {!stats && !loading && user?.role !== 'ADMIN' && (
        <section className={styles.statsSection}>
          <h2 className={styles.sectionTitle}>
            <FaChartLine />
            Ваша статистика
          </h2>
          <div className={styles.actionsGrid}>
            <div className={styles.actionCard}>
              <div className={`${styles.actionIcon} ${styles.teams}`}>
                <FaUsers />
              </div>
              <div className={styles.actionContent}>
                <h3>Команды</h3>
                <p>Просмотрите команды, в которых вы состоите</p>
              </div>
            </div>
            <div className={styles.actionCard}>
              <div className={`${styles.actionIcon} ${styles.projects}`}>
                <FaProjectDiagram />
              </div>
              <div className={styles.actionContent}>
                <h3>Проекты</h3>
                <p>Ваши активные проекты и задачи</p>
              </div>
            </div>
          </div>
        </section>
      )}
    </div>
  );
}

function StatCard({ icon, label, value, type }) {
  return (
    <div className={`${styles.statCard} ${styles[type]}`}>
      <div className={styles.statIcon}>
        {icon}
      </div>
      <div className={styles.statValue}>{value || 0}</div>
      <div className={styles.statLabel}>{label}</div>
    </div>
  );
}
