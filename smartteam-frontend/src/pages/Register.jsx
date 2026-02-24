import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import {
  FaUser,
  FaLock,
  FaRocket,
  FaEnvelope,
  FaUserPlus,
  FaExclamationCircle,
  FaInfoCircle
} from 'react-icons/fa';
import api from '../api/axios';
import styles from '../styles/Register.module.css';

export default function Register() {
  const [formData, setFormData] = useState({
    name: '',
    username: '',
    email: '',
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

  const validateForm = () => {
    if (formData.name.trim().length < 2) {
      toast.error('Имя должно содержать минимум 2 символа');
      return false;
    }

    if (formData.username.trim().length < 3) {
      toast.error('Имя пользователя должно содержать минимум 3 символа');
      return false;
    }

    if (!/\S+@\S+\.\S+/.test(formData.email)) {
      toast.error('Введите корректный email адрес');
      return false;
    }

    if (formData.password.length < 6) {
      toast.error('Пароль должен содержать минимум 6 символов');
      return false;
    }

    return true;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!validateForm()) {
      return;
    }

    setLoading(true);

    try {
      const response = await api.post('/auth/register', formData);

      localStorage.setItem('token', response.data.token);
      localStorage.setItem('user', JSON.stringify(response.data));

      toast.success(`Добро пожаловать, ${response.data.name}! 🎉`, {
        position: 'top-right',
        autoClose: 2000,
      });

      setTimeout(() => {
        navigate('/dashboard');
      }, 500);
    } catch (error) {
      console.error('Registration error:', error);

      const errorMessage = error.response?.data?.message ||
                          error.response?.data?.error ||
                          'Ошибка регистрации. Попробуйте снова.';

      toast.error(errorMessage, {
        position: 'top-right',
        autoClose: 4000,
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.registerContainer}>
      <div className={styles.registerCard}>
        <div className={styles.logoSection}>
          <div className={styles.logo}>
            <FaRocket />
          </div>
          <h1 className={styles.title}>Регистрация</h1>
          <p className={styles.subtitle}>Создайте аккаунт в SmartTeam</p>
        </div>

        <form onSubmit={handleSubmit} className={styles.form}>
          <div className={styles.formGroup}>
            <div className={styles.inputWrapper}>
              <input
                type="text"
                name="name"
                className={styles.input}
                placeholder="Полное имя"
                value={formData.name}
                onChange={handleChange}
                required
                disabled={loading}
              />
              <FaUser className={styles.inputIcon} />
            </div>
          </div>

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
              />
              <FaUserPlus className={styles.inputIcon} />
            </div>
          </div>

          <div className={styles.formGroup}>
            <div className={styles.inputWrapper}>
              <input
                type="email"
                name="email"
                className={styles.input}
                placeholder="Email адрес"
                value={formData.email}
                onChange={handleChange}
                required
                disabled={loading}
              />
              <FaEnvelope className={styles.inputIcon} />
            </div>
          </div>

          <div className={styles.formGroup}>
            <div className={styles.inputWrapper}>
              <input
                type="password"
                name="password"
                className={styles.input}
                placeholder="Пароль (минимум 6 символов)"
                value={formData.password}
                onChange={handleChange}
                required
                disabled={loading}
                minLength={6}
              />
              <FaLock className={styles.inputIcon} />
            </div>
          </div>

          <div className={styles.passwordRequirements}>
            <h4>
              <FaInfoCircle />
              Требования к паролю:
            </h4>
            <ul>
              <li>Минимум 6 символов</li>
              <li>Используйте буквы и цифры для надёжности</li>
            </ul>
          </div>

          <button
            type="submit"
            className={styles.submitButton}
            disabled={loading}
          >
            {loading ? (
              <>
                <span className={styles.spinner}></span>
                <span>Регистрация...</span>
              </>
            ) : (
              'Зарегистрироваться'
            )}
          </button>
        </form>

        <div className={styles.divider}>или</div>

        <div className={styles.loginLink}>
          Уже есть аккаунт?
          <Link to="/login">Войти</Link>
        </div>
      </div>
    </div>
  );
}
