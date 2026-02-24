import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import {
  FaArrowLeft,
  FaPlus,
  FaUsers,
  FaSearch,
  FaUserFriends,
  FaUserTie,
  FaTimes,
  FaCheck
} from 'react-icons/fa';
import api from '../api/axios';
import styles from '../styles/Teams.module.css';

export default function Teams() {
  const [teams, setTeams] = useState([]);
  const [filteredTeams, setFilteredTeams] = useState([]);
  const [showCreate, setShowCreate] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [newTeam, setNewTeam] = useState({ name: '', description: '' });
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    loadTeams();
  }, []);

  useEffect(() => {
    if (searchTerm.trim() === '') {
      setFilteredTeams(teams);
    } else {
      const filtered = teams.filter(team =>
        team.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        team.description?.toLowerCase().includes(searchTerm.toLowerCase())
      );
      setFilteredTeams(filtered);
    }
  }, [searchTerm, teams]);

  const loadTeams = async () => {
    try {
      const { data } = await api.get('/teams/my');
      setTeams(data);
      setFilteredTeams(data);
    } catch (err) {
      console.error('Failed to load teams:', err);
      toast.error('Не удалось загрузить команды');
    } finally {
      setLoading(false);
    }
  };

  const createTeam = async (e) => {
    e.preventDefault();

    if (newTeam.name.trim().length < 3) {
      toast.error('Название команды должно содержать минимум 3 символа');
      return;
    }

    try {
      await api.post('/teams', newTeam);
      toast.success('Команда успешно создана! 🎉');
      setNewTeam({ name: '', description: '' });
      setShowCreate(false);
      loadTeams();
    } catch (err) {
      console.error('Failed to create team:', err);
      const errorMessage = err.response?.data?.message ||
                          err.response?.data?.error ||
                          'Не удалось создать команду';
      toast.error(errorMessage);
    }
  };

  const openTeam = (teamId) => {
    navigate(`/teams/${teamId}`);
  };

  return (
    <div className={styles.teamsContainer}>
      <header className={styles.header}>
        <div className={styles.titleSection}>
          <h1>Мои команды</h1>
          <p>Управление командами и участниками</p>
        </div>
        <div className={styles.headerActions}>
          <button onClick={() => navigate('/dashboard')} className={styles.backBtn}>
            <FaArrowLeft />
            Назад
          </button>
          <button onClick={() => setShowCreate(!showCreate)} className={styles.createBtn}>
            {showCreate ? <FaTimes /> : <FaPlus />}
            {showCreate ? 'Отмена' : 'Создать команду'}
          </button>
        </div>
      </header>

      {showCreate && (
        <div className={styles.createForm}>
          <h3>
            <FaPlus />
            Новая команда
          </h3>
          <form onSubmit={createTeam}>
            <div className={styles.formGroup}>
              <label htmlFor="teamName">Название команды *</label>
              <input
                id="teamName"
                type="text"
                placeholder="Введите название команды"
                value={newTeam.name}
                onChange={(e) => setNewTeam({...newTeam, name: e.target.value})}
                className={styles.input}
                required
                minLength={3}
              />
            </div>
            <div className={styles.formGroup}>
              <label htmlFor="teamDescription">Описание</label>
              <textarea
                id="teamDescription"
                placeholder="Опишите цели и задачи команды"
                value={newTeam.description}
                onChange={(e) => setNewTeam({...newTeam, description: e.target.value})}
                className={styles.textarea}
              />
            </div>
            <div className={styles.formActions}>
              <button
                type="button"
                onClick={() => {
                  setShowCreate(false);
                  setNewTeam({ name: '', description: '' });
                }}
                className={styles.cancelBtn}
              >
                <FaTimes />
                Отмена
              </button>
              <button type="submit" className={styles.submitBtn}>
                <FaCheck />
                Создать команду
              </button>
            </div>
          </form>
        </div>
      )}

      <div className={styles.searchBar}>
        <div className={styles.searchWrapper}>
          <FaSearch className={styles.searchIcon} />
          <input
            type="text"
            placeholder="Поиск команд по названию или описанию..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className={styles.searchInput}
          />
        </div>
      </div>

      {loading ? (
        <div className={styles.emptyState}>
          <div className={styles.emptyIcon}>
            <FaUsers />
          </div>
          <h3>Загрузка команд...</h3>
        </div>
      ) : filteredTeams.length > 0 ? (
        <div className={styles.teamsGrid}>
          {filteredTeams.map(team => (
            <div
              key={team.id}
              onClick={() => openTeam(team.id)}
              className={styles.teamCard}
            >
              <div className={styles.teamHeader}>
                <div className={styles.teamIcon}>
                  <FaUsers />
                </div>
                <div className={styles.teamContent}>
                  <h3 className={styles.teamName}>{team.name}</h3>
                </div>
              </div>
              <p className={styles.teamDescription}>
                {team.description || 'Нет описания'}
              </p>
              <div className={styles.teamInfo}>
                <div className={styles.infoItem}>
                  <FaUserFriends />
                  <span>{team.memberCount || 0} участников</span>
                </div>
                <div className={styles.infoItem}>
                  <FaUserTie />
                  <span>Создатель: {team.createdBy?.name || 'Неизвестно'}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className={styles.emptyState}>
          <div className={styles.emptyIcon}>
            <FaUsers />
          </div>
          <h3>
            {searchTerm ? 'Команды не найдены' : 'У вас пока нет команд'}
          </h3>
          <p>
            {searchTerm
              ? 'Попробуйте изменить поисковый запрос'
              : 'Создайте свою первую команду, чтобы начать работу'}
          </p>
          {!searchTerm && (
            <button onClick={() => setShowCreate(true)} className={styles.createBtn}>
              <FaPlus />
              Создать команду
            </button>
          )}
        </div>
      )}
    </div>
  );
}
