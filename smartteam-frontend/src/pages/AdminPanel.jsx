import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axios';
import styles from '../styles/AdminPanel.module.css';

export default function AdminPanel() {
  const [users, setUsers] = useState([]);
  const [allUsers, setAllUsers] = useState([]);
  const [stats, setStats] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    loadData();
  }, []);

  useEffect(() => {
    if (searchTerm) {
      const filtered = allUsers.filter(u => 
        u.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        u.username.toLowerCase().includes(searchTerm.toLowerCase()) ||
        u.email.toLowerCase().includes(searchTerm.toLowerCase())
      );
      setUsers(filtered);
    } else {
      setUsers(allUsers);
    }
  }, [searchTerm, allUsers]);

  const loadData = async () => {
    try {
      const [usersRes, statsRes] = await Promise.all([
        api.get('/admin/users'),
        api.get('/admin/stats')
      ]);
      setUsers(usersRes.data);
      setAllUsers(usersRes.data);
      setStats(statsRes.data);
    } catch (err) {
      console.error('Failed to load admin data');
    }
  };

  const makeAdmin = async (userId) => {
    try {
      await api.patch(`/admin/users/${userId}/make-admin`);
      loadData();
    } catch (err) {
      alert('Failed to make admin');
    }
  };

  const removeAdmin = async (userId) => {
    try {
      await api.patch(`/admin/users/${userId}/remove-admin`);
      loadData();
    } catch (err) {
      alert('Failed to remove admin');
    }
  };

  const blockUser = async (userId) => {
    try {
      await api.patch(`/admin/users/${userId}/block`);
      loadData();
    } catch (err) {
      alert('Failed to block user');
    }
  };

  const unblockUser = async (userId) => {
    try {
      await api.patch(`/admin/users/${userId}/unblock`);
      loadData();
    } catch (err) {
      alert('Failed to unblock user');
    }
  };

  return (
    <div className={styles.adminPanel}>
      <button onClick={() => navigate('/dashboard')} style={{ marginBottom: '20px', padding: '10px 20px', backgroundColor: '#6c757d', color: 'white', border: 'none', borderRadius: '8px', cursor: 'pointer' }}>
        Back to Dashboard
      </button>
      <h1 className={styles.title}>Admin Panel</h1>

      {stats && (
        <div className={styles.statsGrid}>
          <div className={`${styles.statCard} ${styles.statPrimary}`}>
            <h2 className={styles.statValue}>{stats.totalUsers}</h2>
            <p className={styles.statLabel}>Total Users</p>
          </div>
          <div className={`${styles.statCard} ${styles.statSuccess}`}>
            <h2 className={styles.statValue}>{stats.adminUsers}</h2>
            <p className={styles.statLabel}>Admins</p>
          </div>
          <div className={`${styles.statCard} ${styles.statWarning}`}>
            <h2 className={styles.statValue}>{stats.totalTeams}</h2>
            <p className={styles.statLabel}>Teams</p>
          </div>
          <div className={`${styles.statCard} ${styles.statInfo}`}>
            <h2 className={styles.statValue}>{stats.totalProjects}</h2>
            <p className={styles.statLabel}>Projects</p>
          </div>
        </div>
      )}

      <div className={styles.usersSection}>
        <h2 className={styles.sectionTitle}>Users Management</h2>
        <input 
          type="text" 
          placeholder="Search by name, username or email..." 
          value={searchTerm} 
          onChange={(e) => setSearchTerm(e.target.value)}
          style={{ 
            width: '100%', 
            padding: '12px', 
            marginBottom: '20px', 
            border: '2px solid #e0e0e0', 
            borderRadius: '8px',
            fontSize: '16px'
          }}
        />
        <table className={styles.table}>
          <thead className={styles.tableHeader}>
            <tr>
              <th>Name</th>
              <th>Username</th>
              <th>Role</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.map(user => (
              <tr key={user.id} className={styles.tableRow}>
                <td>{user.name}</td>
                <td>{user.username}</td>
                <td>
                  <span className={`${styles.roleBadge} ${user.role === 'ADMIN' ? styles.roleAdmin : styles.roleMember}`}>
                    {user.role}
                  </span>
                </td>
                <td>
                  <span className={`${styles.statusBadge} ${user.isActive ? styles.statusActive : styles.statusBlocked}`}>
                    {user.isActive ? 'Active' : 'Blocked'}
                  </span>
                </td>
                <td>
                  <div className={styles.actions}>
                    {user.role === 'MEMBER' ? (
                      <button 
                        onClick={() => makeAdmin(user.id)} 
                        className={`${styles.actionBtn} ${styles.makeAdminBtn}`}
                      >
                        Make Admin
                      </button>
                    ) : (
                      <button 
                        onClick={() => removeAdmin(user.id)} 
                        className={`${styles.actionBtn} ${styles.removeAdminBtn}`}
                      >
                        Remove Admin
                      </button>
                    )}
                    {user.isActive ? (
                      <button 
                        onClick={() => blockUser(user.id)} 
                        className={`${styles.actionBtn} ${styles.blockBtn}`}
                      >
                        Block
                      </button>
                    ) : (
                      <button 
                        onClick={() => unblockUser(user.id)} 
                        className={`${styles.actionBtn} ${styles.unblockBtn}`}
                      >
                        Unblock
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}