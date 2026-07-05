import React, {useEffect, useState} from "react";
import {useNavigate, useParams} from "react-router-dom";
import Logo from "../../../logo.svg";
import BackButton from "../../../common/components/BackButton";

function AdminUserEdit() {
    const {id} = useParams(); // взимаме :id от URL
    const navigate = useNavigate();
    const [user, setUser] = useState({
        name: "",
        email: "",
        phone: "",
        role: "",
        spaStudio: "",
        profession: ""
    });
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(true);
    const [studios, setStudios] = useState([]);
    const [professions, setProfessions] = useState([]);

    useEffect(() => {
        fetch("/api/spa-studio/all")
            .then(res => res.json())
            .then(data => setStudios(data))
            .catch(err => console.error("Грешка при зареждане на спа центрове:", err));
    }, []);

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

                let studioId = "";
                if (data.spaStudio) {
                    const studio = studios.find(s => s.displayName === data.spaStudio);
                    if (studio) {
                        studioId = studio.id;
                    }
                }

                let professionId = "";
                if (data.profession) {
                    const profession = professions.find(p => p.name === data.profession);
                    if (profession) {
                        professionId = profession.id;
                    }
                }

                setUser({
                    name: data.name || "",
                    email: data.email || "",
                    phone: data.phone || "",
                    role: data.role || "",
                    spaStudio: studioId,
                    profession: professionId
                });
            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };
        if (studios.length > 0 && professions.length > 0) {
            fetchUser();
        }
    }, [id, studios, professions]);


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
            const payload = { ...user };

            if (payload.role === "CUSTOMER" || payload.role === "ADMIN") {
                delete payload.spaStudio;
                delete payload.profession;
            } else if (payload.role === "RECEPTIONIST") {
                delete payload.profession;
            }

            await fetch(`/api/user/${id}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(user)
            });

            navigate("/admin-user-management");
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
                    <select className="opt-field"
                        name="role"
                        value={user.role}
                        onChange={handleChange}
                        required
                    >
                        <option value="">-- Избери роля --</option>
                        <option value="CUSTOMER">Клиент</option>
                        <option value="SPECIALIST">Специалист</option>
                        <option value="RECEPTIONIST">Рецепционист</option>
                        <option value="ADMIN">Администратор</option>
                    </select>
                    {user.role === "SPECIALIST" && (
                        <>
                            <select className="opt-field"
                                    name="spaStudio"
                                    value={user.spaStudio || ""}
                                    onChange={handleChange}
                                    required
                            >
                                <option value="">-- Избери спа център --</option>
                                {studios.map(studio => (
                                    <option key={studio.id} value={studio.id}>
                                        {studio.displayName}
                                    </option>
                                ))}
                            </select>

                            <select
                                className="opt-field"
                                name="profession"
                                value={user.profession || ""}
                                onChange={handleChange}
                                required
                            >
                                <option value="">-- Избери професия --</option>
                                {professions.map(profession => (
                                    <option key={profession.id} value={profession.id}>
                                        {profession.name}
                                    </option>
                                ))}
                            </select>
                        </>
                    )}

                    {user.role === "RECEPTIONIST" && (
                        <select className="opt-field"
                                name="spaStudio"
                                value={user.spaStudio || ""}
                                onChange={handleChange}
                                required
                        >
                            <option value="">-- Избери спа център --</option>
                            {studios.map(studio => (
                                <option key={studio.id} value={studio.id}>
                                    {studio.displayName}
                                </option>
                            ))}
                        </select>
                    )}
                    <button type="submit" className="form-button">
                        Запази
                    </button>
                </form>
            </div>
        </div>
    );
}

export default AdminUserEdit;
