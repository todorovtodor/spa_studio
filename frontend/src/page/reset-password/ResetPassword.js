import React, { useState, useEffect } from "react";
import { useSearchParams } from "react-router-dom";
import Logo from "../../logo.svg";
import BackButton from "../../common/components/BackButton";

const ResetPassword = () => {
    const [searchParams] = useSearchParams();
    const token = searchParams.get("token");

    const [password, setPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [error, setError] = useState(null);
    const [message, setMessage] = useState("");

    const checkLength = password.length >= 8;
    const hasUpper = /[A-Z]/.test(password);
    const hasLower = /[a-z]/.test(password);
    const hasNumber = /\d/.test(password);
    const hasSymbol = /[^A-Za-z0-9]/.test(password);

    const validPassword = checkLength && hasUpper && hasLower && hasNumber && hasSymbol;

    useEffect(() => {
        if (!token) {
            setMessage("Невалиден или липсващ токен");
        }
    }, [token]);

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (password !== confirmPassword) {
            setError("Паролите не съвпадат");
            return;
        }

        if (!validPassword) {
            setError("Паролата не отговаря на всички изисквания!");
            return;
        }

        try {
            const res = await fetch("/api/login/reset-password", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ token, newPassword: password }),
            });

            if (!res.ok) {
                const errText = await res.text();
                setError(errText || "Грешка при смяна на паролата");
                return;
            }

            const data = await res.text();
            setMessage(data);
            setError(null);

            // Пренасочване към login след 2 секунди
            setTimeout(() => {
                window.location.href = "/login";
            }, 2000);
        } catch (err) {
            setError("Грешка при заявката");
        }
    };

    return (
        <div className="register-page">
            <BackButton fallbackTo="/" />
            <img src={Logo} className="logo" alt="logo"/>
            <div className="form-container">
                <h2 className="form-container-header">Смяна на парола</h2>

                {message && <div className="success-message">{message}</div>}

                {!message.includes("успешно") && (
                    <form onSubmit={handleSubmit}>
                        <input
                            type="password"
                            name="password"
                            placeholder="Нова парола"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                        />
                        {password.length > 0 && (
                            <ul className="password-requirements">
                                <PasswordRequirement label="Поне 8 символа" valid={checkLength}/>
                                <PasswordRequirement label="Поне 1 главна буква" valid={hasUpper}/>
                                <PasswordRequirement label="Поне 1 малка буква" valid={hasLower}/>
                                <PasswordRequirement label="Поне 1 цифра" valid={hasNumber}/>
                                <PasswordRequirement label="Поне 1 специален символ" valid={hasSymbol}/>
                            </ul>
                        )}

                        <input
                            type="password"
                            name="confirmPassword"
                            placeholder="Повтори паролата"
                            value={confirmPassword}
                            onChange={(e) => setConfirmPassword(e.target.value)}
                            required
                        />

                        {error && <div className="error-message">{error}</div>}

                        <button type="submit" className="form-button">Запази</button>
                    </form>
                )}
            </div>
        </div>
    );
};

function PasswordRequirement({ label, valid }) {
    return (
        <li className={valid ? "valid" : ""}>
            {label}
        </li>
    );
}

export default ResetPassword;
