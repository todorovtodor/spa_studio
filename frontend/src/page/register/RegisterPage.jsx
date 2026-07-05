import React, {useState} from 'react';
import './RegisterPage.css';
import Logo from "../../logo.svg";
import BackButton from "../../common/components/BackButton";


const RegisterPage = () => {
    const [error, setError] = useState(null);
    const [formData, setFormData] = useState({
        name: '',
        email: '',
        password: '',
        phone: ''
    });

    const checkLength = formData.password.length >= 8;
    const hasUpper = /[A-Z]/.test(formData.password);
    const hasLower = /[a-z]/.test(formData.password);
    const hasNumber = /\d/.test(formData.password);
    const hasSymbol = /[^A-Za-z0-9]/.test(formData.password);

    const validPassword = checkLength && hasUpper && hasLower && hasNumber && hasSymbol;

    const isValidPhone = (phone) => {
        const cleaned = phone.replace(/\s+/g, "");
        const regex = /^(?:\+359|0)?8[7-9][0-9]{7}$/;
        return regex.test(cleaned);
    };

    const handleChange = (e) => {
        setFormData(prev => ({
            ...prev,
            [e.target.name]: e.target.value
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        console.log('Регистрационни данни:', formData);

        if (!validPassword) {
            setError("Паролата не отговаря на всички изисквания!");
            return;
        }

        if (!isValidPhone(formData.phone)) {
            setError("Въведеният телефонен номер е невалиден!");
            return;
        }

        try {
            const response = await fetch('/api/register', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(formData),
            });

            if (!response.ok) {
                const errorData = await response.json();
                setError(errorData.message || 'Регистрацията не бе успешна');
                return;
            }

            const data = await response.json();
            console.log('Успешна регистрация:', data);

            window.location.href = '/login';
            setError(null);
        } catch (error) {
            console.error('Грешка при регистрация:', error.message);
            setError(error.message);
        }

    };

    return (
        <div className="register-page">
            <BackButton fallbackTo="/" />
            <img src={Logo} className="logo" alt="logo"/>
            <div className="form-container">
                <h2 className="form-container-header">Регистрация</h2>
                <form onSubmit={handleSubmit}>
                    <input
                        type="text"
                        name="name"
                        placeholder="Име"
                        value={formData.name}
                        onChange={handleChange}
                        required
                    />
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

                    {formData.password.length > 0 && (
                        <ul className="password-requirements">
                            <PasswordRequirement label="Поне 8 символа" valid={checkLength}/>
                            <PasswordRequirement label="Поне 1 главна буква" valid={hasUpper}/>
                            <PasswordRequirement label="Поне 1 малка буква" valid={hasLower}/>
                            <PasswordRequirement label="Поне 1 цифра" valid={hasNumber}/>
                            <PasswordRequirement label="Поне 1 специален символ" valid={hasSymbol}/>
                        </ul>
                    )}

                    <input
                        type="phone"
                        name="phone"
                        placeholder="Телефонен номер"
                        value={formData.phone}
                        onChange={handleChange}
                        required
                    />


                    {error && (
                        <div className="error-message">
                            {error}
                        </div>
                    )}
                    <button type="submit" className="form-button">Регистрирай се</button>
                </form>
            </div>
        </div>
    );
};

function PasswordRequirement({label, valid}) {
    return (
        <li className={valid ? "valid" : ""}>
            {label}
        </li>
    );
}

export default RegisterPage;
