import React, { useState } from 'react';
import './LoginPage.css';
import Logo from './../../logo.svg';
import { jwtDecode } from "jwt-decode";
import { UserRole } from "../../common/enum/UserRole";
import BackButton from "../../common/components/BackButton";

function handleToken(token) {
    localStorage.setItem("jwtToken", token);
    const decodedToken = jwtDecode(token);
    const { name, role, id } = decodedToken;

    localStorage.setItem("name", name);
    localStorage.setItem("role", role);
    localStorage.setItem("id", id);

    if (role === UserRole.Customer) {
        window.location.href = '/customer-home-page';
    } else if (role === UserRole.Receptionist) {
        window.location.href = '/receptionist-home-page';
    } else if (role === UserRole.Specialist) {
        window.location.href = '/specialist-home-page';
    } else if (role === UserRole.Admin) {
        window.location.href = '/admin-home-page';
    }
}

function LoginPage() {
    const [error, setError] = useState(null);
    const [formData, setFormData] = useState({ email: '', password: '' });

    const [showForgot, setShowForgot] = useState(false);
    const [forgotEmail, setForgotEmail] = useState('');
    const [forgotMessage, setForgotMessage] = useState('');

    const handleChange = (e) => {
        setFormData(prev => ({ ...prev, [e.target.name]: e.target.value }));
    };

    const handleLogin = async (e) => {
        e.preventDefault();
        try {
            const response = await fetch('/api/login/', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(formData),
            });

            const data = await response.json();

            if (!response.ok) {
                setError(data.message || 'Входът не бе успешен');
                return;
            }

            if (data.token) {
                handleToken(data.token);
                setError(null);
            } else {
                setError("Сървърът не върна token");
            }

        } catch (error) {
            console.error('Грешка при вход:', error.message);
            setError("Възникна неочаквана грешка. Моля, опитайте отново.");
        }
    };

    const handleForgotPassword = async () => {
        try {
            const res = await fetch('/api/login/forgot-password', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email: forgotEmail }),
            });

            if (!res.ok) {
                const data = await res.json();
                setForgotMessage(data.message || "Грешка при заявката");
                return;
            }

            setForgotMessage("Имейлът за възстановяване беше изпратен успешно!");
        } catch (err) {
            setForgotMessage("Грешка при изпращане на имейл");
        }
    };

    return (
        <div className="login-page">
            <BackButton fallbackTo="/" />
            <img src={Logo} className="logo" alt="logo" />
            <div className="form-container">
                <h2 className="form-container-header">Вход</h2>
                <form onSubmit={handleLogin}>
                    <input
                        type="email"
                        name="email"
                        placeholder="Имейл"
                        value={formData.email}
                        onChange={handleChange}
                        required
                    />
                    <input
                        type="password"
                        name="password"
                        placeholder="Парола"
                        value={formData.password}
                        onChange={handleChange}
                        required
                    />

                    {error && <div className="error-message">{error}</div>}

                    <button type="submit" className="form-button">Влез</button>
                </form>

                <button
                    className="forgot-password-button"
                    onClick={() => setShowForgot(true)}
                    style={{ marginTop: "10px", background: "none", border: "none", color: "#007BFF", cursor: "pointer" }}
                >
                    Забравена парола?
                </button>

                {showForgot && (
                    <div className="popup-overlay">
                        <div className="popup-window">
                            <button className="popup-close" onClick={() => setShowForgot(false)}>×</button>
                            <h3>Въведете вашия имейл</h3>
                            <input
                                type="email"
                                placeholder="Имейл"
                                value={forgotEmail}
                                onChange={(e) => setForgotEmail(e.target.value)}
                            />
                            <button onClick={handleForgotPassword}>Изпрати</button>
                            {forgotMessage && <p>{forgotMessage}</p>}
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
}

export default LoginPage;
