import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaUser, FaLock, FaRocket, FaInfoCircle } from 'react-icons/fa';
import api from '../api/axios';
import styles from '../styles/Login.module.css';

function Login() {
  const [formData, setFormData] = useState({
    username: '',
    password: ''
  });
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      const response = await api.post('/auth/login', formData);

      // Сохраняем токен и данные пользователя
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('user', JSON.stringify(response.data));

      toast.success(`Добро пожаловать, ${response.data.name}! 🎉`, {
        position: 'top-right',
        autoClose: 1500,
      });

      // ✅ ИСПРАВЛЕНО: Используем navigate вместо setTimeout
      navigate('/dashboard');
    } catch (error) {
      console.error('Login error:', error);

      const errorMessage = error.response?.data?.message ||
                          error.response?.data?.error ||
                          'Ошибка входа. Проверьте логин и пароль.';

      toast.error(errorMessage, {
        position: 'top-right',
        autoClose: 4000,
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.loginContainer}>
      <div className={styles.loginCard}>
        <div className={styles.logoSection}>
          <div className={styles.logo}>
            <FaRocket />
          </div>
          <h1 className={styles.title}>SmartTeam</h1>
          <p className={styles.subtitle}>Управление командами нового поколения</p>
        </div>

        <form onSubmit={handleSubmit} className={styles.form}>
          <div className={styles.formGroup}>
            <div className={styles.inputWrapper}>
              <input
                type="text"
                name="username"
                className={styles.input}
                placeholder="Имя пользователя"
                value={formData.username}
                onChange={handleChange}
                required
                disabled={loading}
                autoComplete="username"
              />
              <FaUser className={styles.inputIcon} />
            </div>
          </div>

          <div className={styles.formGroup}>
            <div className={styles.inputWrapper}>
              <input
                type="password"
                name="password"
                className={styles.input}
                placeholder="Пароль"
                value={formData.password}
                onChange={handleChange}
                required
                disabled={loading}
                autoComplete="current-password"
              />
              <FaLock className={styles.inputIcon} />
            </div>
          </div>

          <div className={styles.forgotPassword}>
            <Link to="/forgot-password">Забыли пароль?</Link>
          </div>

          <button
            type="submit"
            className={styles.submitButton}
            disabled={loading}
          >
            {loading ? (
              <>
                <span className={styles.spinner}></span>
                <span>Вход...</span>
              </>
            ) : (
              'Войти'
            )}
          </button>
        </form>

        <div className={styles.divider}>или</div>

        <div className={styles.registerLink}>
          Нет аккаунта?
          <Link to="/register">Зарегистрироваться</Link>
        </div>

        <div className={styles.demoHint}>
          <h4>
            <FaInfoCircle /> Демо доступ:
          </h4>
          <p>
            <strong>Админ:</strong> admin / admin123<br />
            <strong>Пользователь:</strong> john / password123
          </p>
        </div>
      </div>
    </div>
  );
}

export default Login;