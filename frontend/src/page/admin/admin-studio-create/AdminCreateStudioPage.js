import React, {useState} from 'react';
import './AdminCreateStudioPage.css';
import Logo from '../../../logo.svg';
import BackButton from "../../../common/components/BackButton";

function AdminCreateStudioPage() {
    const [error, setError] = useState(null);
    const [formData, setFormData] = useState({
        name: '',
        address: '',
        managerEmail: ''
    });

    const handleChange = (e) => {
        setFormData(prev => ({
            ...prev,
            [e.target.name]: e.target.value
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        console.log('Данни на спа център:', formData);

        try {
            const response = await fetch('/api/spa-studio/create', {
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

            window.location.href = '/admin-studio-management';
            setError(null);
        } catch (error) {
            console.error('Грешка:', error.message);
            setError(error.message);
        }

    };

    return (
        <div className="register-page">
            <BackButton />
            <img src={Logo} className="logo" alt="logo"/>
            <div className="form-container">
                <h2 className="form-container-header">Създаване на спа център</h2>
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
                        type="text"
                        name="address"
                        placeholder="Адрес"
                        value={formData.address}
                        onChange={handleChange}
                        required
                    />

                    <input
                        type="email"
                        name="managerEmail"
                        placeholder="Имейл на мениджър"
                        value={formData.managerEmail}
                        onChange={handleChange}
                        required
                    />

                    {error && (
                        <div className="error-message">
                            {error}
                        </div>
                    )}
                    <button type="submit" className="form-button">Създай спа център</button>
                </form>
            </div>
        </div>
    );
}


export default AdminCreateStudioPage;
