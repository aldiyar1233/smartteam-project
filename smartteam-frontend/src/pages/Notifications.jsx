import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axios';
import styles from '../styles/Notifications.module.css';

export default function Notifications() {
  const [notifications, setNotifications] = useState([]);
  const navigate = useNavigate();

  useEffect(() => {
    loadNotifications();
  }, []);

  const loadNotifications = async () => {
    try {
      const { data } = await api.get('/notifications');
      setNotifications(data);
    } catch (err) {
      console.error('Failed to load notifications');
    }
  };

  const acceptInvite = async (id) => {
    try {
      await api.post(`/teams/invitations/${id}/accept`);
      alert('Invitation accepted successfully');
      loadNotifications();
    } catch (err) {
      alert('Failed to accept invitation');
    }
  };

  const rejectInvite = async (id) => {
    try {
      await api.post(`/teams/invitations/${id}/reject`);
      alert('Invitation rejected');
      loadNotifications();
    } catch (err) {
      alert('Failed to reject invitation');
    }
  };

  return (
    <div className={styles.notifications}>
      <button onClick={() => navigate('/dashboard')} style={{ marginBottom: '20px', padding: '10px 20px', backgroundColor: '#6c757d', color: 'white', border: 'none', borderRadius: '8px', cursor: 'pointer' }}>
        Back to Dashboard
      </button>
      <h1 className={styles.title}>Notifications</h1>
      
      {notifications.length === 0 ? (
        <p className={styles.emptyState}>No new notifications</p>
      ) : (
        <div className={styles.notificationsList}>
          {notifications.map(notif => (
            <div key={notif.id} className={styles.notificationCard}>
              <h3 className={styles.teamName}>{notif.teamName}</h3>
              <p className={styles.message}>{notif.message}</p>
              <p className={styles.meta}>
                Invited by: {notif.invitedBy} | {new Date(notif.invitedAt).toLocaleString()}
              </p>
              
              <div className={styles.actions}>
                <button 
                  onClick={() => acceptInvite(notif.id)} 
                  className={styles.acceptBtn}
                >
                  Accept
                </button>
                <button 
                  onClick={() => rejectInvite(notif.id)} 
                  className={styles.rejectBtn}
                >
                  Reject
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}