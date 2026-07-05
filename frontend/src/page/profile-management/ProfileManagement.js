import React, { useEffect, useState } from "react";
import Logo from "../../logo.svg";
import BackButton from "../../common/components/BackButton";

function ProfileManagement() {
    const userId = localStorage.getItem("id");

    const [user, setUser] = useState({
        name: "",
        email: "",
        phone: "",
        role: "",
        spaStudio: "",
        profession: ""
    });

    const [passwords, setPasswords] = useState({
        newPassword: "",
        confirmPassword: ""
    });

    const [professions, setProfessions] = useState([]);
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(true);

    const checkLength = passwords.newPassword.length >= 8;
    const hasUpper = /[A-Z]/.test(passwords.newPassword);
    const hasLower = /[a-z]/.test(passwords.newPassword);
    const hasNumber = /\d/.test(passwords.newPassword);
    const hasSymbol = /[^A-Za-z0-9]/.test(passwords.newPassword);

    const roleTranslations = {
        "ADMIN": "Администратор",
        "CUSTOMER": "Клиент",
        "RECEPTIONIST": "Рецепционист",
        "SPECIALIST": "Специалист"
    };

    const validPassword =
        checkLength && hasUpper && hasLower && hasNumber && hasSymbol;

    useEffect(() => {
        const fetchUser = async () => {
            try {
                const response = await fetch(`/api/user/${userId}`);
                if (!response.ok) throw new Error("Неуспешно зареждане на потребител");
                const data = await response.json();

                setUser({
                    name: data.name || "",
                    email: data.email || "",
                    phone: data.phone || "",
                    role: data.role || "",
                    spaStudio: data.spaStudio || "",
                    profession: data.profession?.id || "" // assuming backend връща обект със profession
                });
            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };

        if (userId) fetchUser();
    }, [userId]);

    useEffect(() => {
        const fetchUser = async () => {
            try {
                const response = await fetch(`/api/user/${userId}`);
                if (!response.ok) throw new Error("Неуспешно зареждане на потребител");
                const data = await response.json();

                let professionId = "";
                if (data.profession) {
                    // fetch професиите, за да намерим id-то по името
                    const resProf = await fetch("/api/profession/all");
                    const profData = await resProf.json();
                    const found = profData.find(p => p.name === data.profession);
                    professionId = found ? found.id : "";
                    setProfessions(profData); // сетваме списъка с професии
                }

                setUser({
                    name: data.name || "",
                    email: data.email || "",
                    phone: data.phone || "",
                    role: data.role || "",
                    spaStudio: data.spaStudio || "",
                    profession: professionId
                });
            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };

        if (userId) fetchUser();
    }, [userId]);


    const handleChange = (e) => {
        const { name, value } = e.target;
        setUser((prev) => ({
            ...prev,
            [name]: value
        }));
    };

    const handlePasswordChange = (e) => {
        const { name, value } = e.target;
        setPasswords((prev) => ({
            ...prev,
            [name]: value
        }));
    };

    const isValidPhone = (phone) => {
        const cleaned = phone.replace(/\s+/g, "");
        const regex = /^(?:\+359|0)?8[7-9][0-9]{7}$/;
        return regex.test(cleaned);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError(null);

        if (!isValidPhone(user.phone)) {
            setError("Въведеният телефонен номер е невалиден!");
            return;
        }

        if (passwords.newPassword) {
            if (!validPassword) {
                setError("Паролата не отговаря на изискванията!");
                return;
            }

            if (passwords.newPassword !== passwords.confirmPassword) {
                setError("Паролите не съвпадат!");
                return;
            }
        }

        try {
            const payload = { ...user };

            delete payload.spaStudio;

            if (user.role === "CUSTOMER" || user.role === "ADMIN" || user.role === "RECEPTIONIST") {
                delete payload.profession;
            } else if (user.role === "SPECIALIST") {
                // тук конвертираме id-то обратно в име
                const professionObj = professions.find(p => p.id === user.profession);
                payload.profession = professionObj ? professionObj.name : "";
            }

            if (passwords.newPassword) {
                payload.password = passwords.newPassword;
            }

            await fetch(`/api/user/${userId}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(payload)
            });
            localStorage.setItem("name", user.name);
            window.location.reload();
        } catch (err) {
            setError(err.message);
        }
    };

    if (loading) return <div>Зареждане...</div>;

    return (
        <div className="edit-page">
            <BackButton />
            <img src={Logo} className="edit-logo" alt="logo" />
            <div className="form-container">
                <h2 className="form-container-header">Моят профил</h2>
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
                        type="text"
                        name="phone"
                        value={user.phone}
                        onChange={handleChange}
                        placeholder="Телефонен номер"
                        required
                    />
                    <input
                        type="text"
                        name="role"
                        value={roleTranslations[user.role] || user.role}
                        disabled
                        placeholder="Роля"
                    />

                    {user.role === "RECEPTIONIST" && (
                        <input
                            type="text"
                            name="spaStudio"
                            value={user.spaStudio}
                            disabled
                            placeholder="Спа център"
                        />
                    )}

                    {user.role === "SPECIALIST" && (
                        <>
                            <input
                                type="text"
                                name="spaStudio"
                                value={user.spaStudio}
                                disabled
                                placeholder="Спа център"
                            />
                            <select
                                className="opt-field"
                                name="profession"
                                value={user.profession || ""}
                                onChange={handleChange}
                                required
                            >
                                <option value="">-- Избери професия --</option>
                                {professions.map((profession) => (
                                    <option key={profession.id} value={profession.id}>
                                        {profession.name}
                                    </option>
                                ))}
                            </select>
                        </>
                    )}

                    <h3>Смяна на парола</h3>
                    <input
                        type="password"
                        name="newPassword"
                        value={passwords.newPassword}
                        onChange={handlePasswordChange}
                        placeholder="Нова парола"
                    />

                    {passwords.newPassword.length > 0 && (
                        <ul className="password-requirements">
                            <PasswordRequirement label="Поне 8 символа" valid={checkLength} />
                            <PasswordRequirement label="Поне 1 главна буква" valid={hasUpper} />
                            <PasswordRequirement label="Поне 1 малка буква" valid={hasLower} />
                            <PasswordRequirement label="Поне 1 цифра" valid={hasNumber} />
                            <PasswordRequirement label="Поне 1 специален символ" valid={hasSymbol} />
                        </ul>
                    )}

                    <input
                        type="password"
                        name="confirmPassword"
                        value={passwords.confirmPassword}
                        onChange={handlePasswordChange}
                        placeholder="Потвърди парола"
                    />

                    {error && <div className="error-message">{error}</div>}

                    <button type="submit" className="form-button">
                        Запази
                    </button>
                </form>
            </div>
        </div>
    );
}

function PasswordRequirement({ label, valid }) {
    return <li className={valid ? "valid" : ""}>{label}</li>;
}

export default ProfileManagement;
