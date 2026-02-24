import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import {
  FaArrowLeft,
  FaUsers,
  FaUserPlus,
  FaProjectDiagram,
  FaPaperPlane,
  FaUser,
  FaCheck,
  FaClock,
  FaComments
} from 'react-icons/fa';
import api from '../api/axios';
import styles from '../styles/TeamDetail.module.css';

export default function TeamDetail() {
  const { teamId } = useParams();
  const navigate = useNavigate();
  const [team, setTeam] = useState(null);
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState('');
  const [showInvite, setShowInvite] = useState(false);
  const [inviteUsername, setInviteUsername] = useState('');
  const [showCreateProject, setShowCreateProject] = useState(false);
  const [newProject, setNewProject] = useState({
    name: '',
    description: '',
    startDate: '',
    endDate: ''
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadTeam();
    loadMessages();
  }, [teamId]);

  const loadTeam = async () => {
    try {
      const { data } = await api.get(`/teams/${teamId}`);
      setTeam(data);
    } catch (err) {
      console.error('Failed to load team:', err);
      toast.error('Не удалось загрузить команду');
    } finally {
      setLoading(false);
    }
  };

  const loadMessages = async () => {
    try {
      const { data } = await api.get(`/chat/messages/${teamId}`);
      setMessages(data);
    } catch (err) {
      console.error('Failed to load messages');
    }
  };

  const sendMessage = async (e) => {
    e.preventDefault();
    if (!newMessage.trim()) return;

    try {
      await api.post('/chat/send', { teamId, text: newMessage });
      setNewMessage('');
      loadMessages();
      toast.success('Сообщение отправлено');
    } catch (err) {
      toast.error('Не удалось отправить сообщение');
    }
  };

  const inviteUser = async (e) => {
    e.preventDefault();
    try {
      await api.post('/teams/invite', { teamId, username: inviteUsername });
      toast.success('Приглашение отправлено! 🎉');
      setInviteUsername('');
      setShowInvite(false);
      loadTeam();
    } catch (err) {
      const errorMessage = err.response?.data?.message || 'Не удалось пригласить пользователя';
      toast.error(errorMessage);
    }
  };

  const createProject = async (e) => {
    e.preventDefault();
    try {
      await api.post('/projects', { ...newProject, teamId });
      toast.success('Проект создан успешно! 🎉');
      setShowCreateProject(false);
      setNewProject({ name: '', description: '', startDate: '', endDate: '' });
      navigate('/projects');
    } catch (err) {
      const errorMessage = err.response?.data?.message || 'Не удалось создать проект';
      toast.error(errorMessage);
    }
  };

  if (loading) {
    return (
      <div className={styles.teamDetail}>
        <div className={styles.emptyState}>
          <div className={styles.emptyIcon}>
            <FaUsers />
          </div>
          <h3>Загрузка команды...</h3>
        </div>
      </div>
    );
  }

  if (!team) {
    return (
      <div className={styles.teamDetail}>
        <div className={styles.emptyState}>
          <div className={styles.emptyIcon}>
            <FaUsers />
          </div>
          <h3>Команда не найдена</h3>
          <button onClick={() => navigate('/teams')} className={styles.backBtn}>
            <FaArrowLeft />
            Вернуться к командам
          </button>
        </div>
      </div>
    );
  }

  const getInitials = (name) => {
    return name?.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2) || 'U';
  };

  return (
    <div className={styles.teamDetail}>
      <div className={styles.header}>
        <button onClick={() => navigate('/teams')} className={styles.backBtn}>
          <FaArrowLeft />
          Назад к командам
        </button>
      </div>

      <div className={styles.teamHeader}>
        <div className={styles.teamIcon}>
          <FaUsers />
        </div>
        <h1 className={styles.teamName}>{team.name}</h1>
        <p className={styles.teamDescription}>{team.description || 'Нет описания'}</p>
        <div className={styles.teamMeta}>
          <div className={styles.metaItem}>
            <FaUsers />
            <span>{team.memberCount} участников</span>
          </div>
          <div className={styles.metaItem}>
            <FaUser />
            <span>Создатель: {team.createdBy?.name}</span>
          </div>
        </div>
      </div>

      <div className={styles.actions}>
        <button
          onClick={() => setShowInvite(!showInvite)}
          className={`${styles.actionBtn} ${styles.inviteBtn}`}
        >
          <FaUserPlus />
          {showInvite ? 'Отменить' : 'Пригласить участника'}
        </button>
        <button
          onClick={() => setShowCreateProject(!showCreateProject)}
          className={`${styles.actionBtn} ${styles.createProjectBtn}`}
        >
          <FaProjectDiagram />
          {showCreateProject ? 'Отменить' : 'Создать проект'}
        </button>
      </div>

      {showInvite && (
        <div className={styles.form}>
          <h3 className={styles.formTitle}>
            <FaUserPlus />
            Пригласить участника
          </h3>
          <form onSubmit={inviteUser}>
            <div className={styles.formGroup}>
              <label className={styles.formLabel}>Имя пользователя</label>
              <input
                type="text"
                placeholder="Введите username"
                value={inviteUsername}
                onChange={(e) => setInviteUsername(e.target.value)}
                className={styles.formInput}
                required
              />
            </div>
            <div className={styles.formActions}>
              <button
                type="button"
                onClick={() => {
                  setShowInvite(false);
                  setInviteUsername('');
                }}
                className={styles.cancelBtn}
              >
                Отмена
              </button>
              <button type="submit" className={styles.submitBtn}>
                <FaPaperPlane />
                Отправить приглашение
              </button>
            </div>
          </form>
        </div>
      )}

      {showCreateProject && (
        <div className={styles.form}>
          <h3 className={styles.formTitle}>
            <FaProjectDiagram />
            Создать проект
          </h3>
          <form onSubmit={createProject}>
            <div className={styles.formGroup}>
              <label className={styles.formLabel}>Название проекта *</label>
              <input
                type="text"
                placeholder="Введите название проекта"
                value={newProject.name}
                onChange={(e) => setNewProject({...newProject, name: e.target.value})}
                className={styles.formInput}
                required
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.formLabel}>Описание</label>
              <textarea
                placeholder="Описание проекта"
                value={newProject.description}
                onChange={(e) => setNewProject({...newProject, description: e.target.value})}
                className={styles.formTextarea}
                rows="3"
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.formLabel}>Дата начала</label>
              <input
                type="date"
                value={newProject.startDate}
                onChange={(e) => setNewProject({...newProject, startDate: e.target.value})}
                className={styles.formInput}
              />
            </div>
            <div className={styles.formGroup}>
              <label className={styles.formLabel}>Дата окончания</label>
              <input
                type="date"
                value={newProject.endDate}
                onChange={(e) => setNewProject({...newProject, endDate: e.target.value})}
                className={styles.formInput}
              />
            </div>
            <div className={styles.formActions}>
              <button
                type="button"
                onClick={() => {
                  setShowCreateProject(false);
                  setNewProject({ name: '', description: '', startDate: '', endDate: '' });
                }}
                className={styles.cancelBtn}
              >
                Отмена
              </button>
              <button type="submit" className={styles.submitBtn}>
                <FaProjectDiagram />
                Создать проект
              </button>
            </div>
          </form>
        </div>
      )}

      <div className={styles.content}>
        <div className={styles.section}>
          <h2 className={styles.sectionTitle}>
            <FaUsers />
            Участники ({team.memberCount})
          </h2>
          <div className={styles.membersGrid}>
            {team.members && team.members.length > 0 ? (
              team.members.map(member => (
                <div key={member.id} className={styles.memberCard}>
                  <div className={styles.memberInfo}>
                    <div className={styles.memberAvatar}>
                      {getInitials(member.user.name)}
                    </div>
                    <div className={styles.memberDetails}>
                      <h4>{member.user.name}</h4>
                      <p>@{member.user.username}</p>
                    </div>
                  </div>
                  <span
                    className={`${styles.statusBadge} ${
                      member.status === 'ACCEPTED' ? styles.statusAccepted : styles.statusPending
                    }`}
                  >
                    {member.status === 'ACCEPTED' ? (
                      <>
                        <FaCheck /> Участник
                      </>
                    ) : (
                      <>
                        <FaClock /> Ожидание
                      </>
                    )}
                  </span>
                </div>
              ))
            ) : (
              <div className={styles.emptyState}>
                <FaUsers className={styles.emptyIcon} />
                <p>Пока нет участников</p>
              </div>
            )}
          </div>
        </div>

        <div className={`${styles.section} ${styles.chatSection}`}>
          <h2 className={styles.sectionTitle}>
            <FaComments />
            Чат команды
          </h2>
          <div className={styles.chatMessages}>
            {messages.length > 0 ? (
              messages.map(msg => (
                <div key={msg.id} className={styles.message}>
                  <div className={styles.messageHeader}>
                    <span className={styles.messageSender}>{msg.sender.name}</span>
                    <span className={styles.messageTime}>
                      {new Date(msg.sentAt).toLocaleString()}
                    </span>
                  </div>
                  <p className={styles.messageText}>{msg.text}</p>
                </div>
              ))
            ) : (
              <div className={styles.emptyState}>
                <FaComments className={styles.emptyIcon} />
                <p>Сообщений пока нет. Начните общение!</p>
              </div>
            )}
          </div>

          <form onSubmit={sendMessage} className={styles.chatForm}>
            <input
              type="text"
              placeholder="Введите сообщение..."
              value={newMessage}
              onChange={(e) => setNewMessage(e.target.value)}
              className={styles.chatInput}
            />
            <button type="submit" className={styles.sendBtn} disabled={!newMessage.trim()}>
              <FaPaperPlane />
              Отправить
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
