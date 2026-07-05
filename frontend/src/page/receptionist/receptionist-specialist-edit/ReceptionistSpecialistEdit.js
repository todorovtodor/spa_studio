import React, {useEffect, useState} from "react";
import {useNavigate, useParams} from "react-router-dom";
import Logo from "../../../logo.svg";
import BackButton from "../../../common/components/BackButton";

function ReceptionistSpecialistEdit() {
    const {id} = useParams();
    const navigate = useNavigate();
    const [user, setUser] = useState({
        name: "",
        email: "",
        phone: "",
        profession: ""
    });

    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(true);
    const [professions, setProfessions] = useState([]);


    useEffect(() => {
        fetch("/api/profession/all")
            .then(res => res.json())
            .then(data => setProfessions(data))
            .catch(err => console.error("Грешка при зареждане на професии:", err));
    }, []);

    useEffect(() => {
        const fetchUser = async () => {
            try {
                const response = await fetch(`/api/user/${id}`);
                if (!response.ok) throw new Error("Неуспешно зареждане на потребител");
                const data = await response.json();

                setUser({
                    name: data.name || "",
                    email: data.email || "",
                    phone: data.phone || "",
                    profession: data.profession || ""
                });
            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };
        if (professions.length > 0) {
            fetchUser();
        }
    }, [id, professions]);


    const handleChange = (e) => {
        const {name, value} = e.target;
        setUser((prev) => ({
            ...prev,
            [name]: value
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError(null);

        try {
            await fetch(`/api/user/specialist/${id}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(user)
            });

            navigate("/receptionist-specialist-management");
        } catch (err) {
            setError(err.message);
        }
    };

    if (loading) return <div>Зареждане...</div>;
    if (error) return <div className="error-message">{error}</div>;

    return (
        <div className="edit-page">
            <BackButton />
            <img src={Logo} className="edit-logo" alt="logo"/>
            <div className="form-container">
                <h2 className="form-container-header">Редакция на потребител</h2>
                <form onSubmit={handleSubmit}>
                    <input
                        type="text"
                        name="name"
                        value={user.name}
                        onChange={handleChange}
                        placeholder="Име"
                        required
                    />
                    <input
                        type="email"
                        name="email"
                        value={user.email}
                        onChange={handleChange}
                        placeholder="Имейл"
                        required
                    />
                    <input
                        type="phone"
                        name="phone"
                        value={user.phone}
                        onChange={handleChange}
                        placeholder="Телефонен номер"
                        required
                    />

                    <select
                        className="opt-field"
                        name="profession"
                        value={user.profession || ""}
                        onChange={handleChange}
                        required
                    >
                        <option value="">-- Избери професия --</option>
                        {professions.map(profession => (
                            <option key={profession.id} value={profession.name}>
                                {profession.name}
                            </option>
                        ))}
                    </select>

                    <button type="submit" className="form-button">
                        Запази
                    </button>
                </form>
            </div>
        </div>
    );
}

export default ReceptionistSpecialistEdit;
