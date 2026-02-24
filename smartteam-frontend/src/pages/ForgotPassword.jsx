import { useState } from 'react';
import { Link } from 'react-router-dom';
import { toast } from 'react-toastify';
import { FaEnvelope, FaKey, FaCheckCircle } from 'react-icons/fa';
import api from '../api/axios';
import styles from '../styles/ForgotPassword.module.css';

export default function ForgotPassword() {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!/\S+@\S+\.\S+/.test(email)) {
      toast.error('Введите корректный email адрес');
      return;
    }

    setLoading(true);

    try {
      await api.post('/auth/forgot-password', { email });

      setSuccess(true);
      toast.success('Инструкции по восстановлению пароля отправлены на email!', {
        position: 'top-right',
        autoClose: 4000,
      });
    } catch (error) {
      console.error('Forgot password error:', error);

      const errorMessage = error.response?.data?.message ||
                          error.response?.data?.error ||
                          'Ошибка отправки письма. Попробуйте позже.';

      toast.error(errorMessage, {
        position: 'top-right',
        autoClose: 4000,
      });
    } finally {
      setLoading(false);
    }
  };

  if (success) {
    return (
      <div className={styles.forgotPasswordContainer}>
        <div className={styles.forgotPasswordCard}>
          <div className={styles.logoSection}>
            <div className={styles.logo}>
              <FaCheckCircle />
            </div>
            <h1 className={styles.title}>Письмо отправлено!</h1>
            <p className={styles.subtitle}>
              Проверьте ваш email. Мы отправили инструкции по восстановлению пароля на адрес <strong>{email}</strong>
            </p>
          </div>

          <div className={styles.successMessage}>
            <FaCheckCircle />
            <div>
              <strong>Что делать дальше?</strong>
              <p style={{ margin: '0.5rem 0 0 0', fontSize: '0.9rem' }}>
                Откройте письмо и следуйте инструкциям для сброса пароля.
                Если письмо не пришло, проверьте папку "Спам".
              </p>
            </div>
          </div>

          <div className={styles.divider}>или</div>

          <div className={styles.loginLink}>
            <Link to="/login">Вернуться к входу</Link>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className={styles.forgotPasswordContainer}>
      <div className={styles.forgotPasswordCard}>
        <div className={styles.logoSection}>
          <div className={styles.logo}>
            <FaKey />
          </div>
          <h1 className={styles.title}>Забыли пароль?</h1>
          <p className={styles.subtitle}>
            Введите ваш email адрес и мы отправим вам инструкции для восстановления пароля
          </p>
        </div>

        <form onSubmit={handleSubmit} className={styles.form}>
          <div className={styles.formGroup}>
            <div className={styles.inputWrapper}>
              <input
                type="email"
                className={styles.input}
                placeholder="Email адрес"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                disabled={loading}
              />
              <FaEnvelope className={styles.inputIcon} />
            </div>
          </div>

          <button
            type="submit"
            className={styles.submitButton}
            disabled={loading}
          >
            {loading ? (
              <>
                <span className={styles.spinner}></span>
                <span>Отправка...</span>
              </>
            ) : (
              'Отправить инструкции'
            )}
          </button>
        </form>

        <div className={styles.divider}>или</div>

        <div className={styles.loginLink}>
          Вспомнили пароль?
          <Link to="/login">Войти</Link>
        </div>
      </div>
    </div>
  );
}
