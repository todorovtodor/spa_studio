import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import Logo from "../../logo.svg";
import BackButton from "../../common/components/BackButton";

function StudioEdit() {
    const { id } = useParams(); // взимаме :id от URL
    const navigate = useNavigate();
    const [studio, setStudio] = useState({
        name: "",
        address: "",
        manager: ""
    });
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(true);
    const [fieldErrors, setFieldErrors] = useState({});

    useEffect(() => {
        const fetchStudio = async () => {
            try {
                const response = await fetch(`/api/spa-studio/${id}`);
                if (!response.ok) throw new Error("Неуспешно зареждане на спа център");
                const data = await response.json();
                setStudio(data);
            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };
        fetchStudio();
    }, [id]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setStudio((prev) => ({
            ...prev,
            [name]: value
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError(null);
        setFieldErrors({}); // изчистваме старите грешки

        try {
            const response = await fetch(`/api/spa-studio/${id}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(studio)
            });

            if (!response.ok) {
                const errorData = await response.json();
                setFieldErrors({ manager: errorData.message });
                return;
            }

            alert("Успешно обновяване!");
            navigate("/admin-studio-management");
        } catch (err) {
            setError(err.message);
        }
    };


    if (loading) return <div>Зареждане...</div>;
    if (error) return <div className="error-message">{error}</div>;

    return (
        <div className="edit-page">
            <BackButton />
            <img src={Logo} className="edit-logo" alt="logo" />
            <div className="form-container">
                <h2 className="form-container-header">Редакция на спа център</h2>
                <form onSubmit={handleSubmit}>
                    <input
                        type="text"
                        name="name"
                        value={studio.name}
                        onChange={handleChange}
                        placeholder="Име на спа център"
                        required
                    />
                    <input
                        type="text"
                        name="address"
                        value={studio.address}
                        onChange={handleChange}
                        placeholder="Адрес"
                        required
                    />
                    <input
                        type="email"
                        name="manager"
                        value={studio.manager}
                        onChange={handleChange}
                        placeholder="Имейл на управителя"
                        required
                    />

                    {fieldErrors.manager && (
                        <div className="error-message">{fieldErrors.manager}</div>
                    )}

                    <button type="submit" className="form-button">
                        Запази
                    </button>
                </form>
            </div>
        </div>
    );
}

export default StudioEdit;
