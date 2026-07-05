import React, {useEffect, useState} from 'react';
import {FaEdit, FaTrash} from 'react-icons/fa';
import Logo from '../../../logo.svg';
import BackButton from "../../../common/components/BackButton";

function AdminUserManagement() {
    const [users, setUser] = useState([]);
    const [searchName, setSearchName] = useState("");
    const [searchEmail, setSearchEmail] = useState("");
    const [searchRole, setSearchRole] = useState("");

    const roleTranslations = {
        "ADMIN": "Администратор",
        "CUSTOMER": "Клиент",
        "RECEPTIONIST": "Рецепционист",
        "SPECIALIST": "Специалист"
    };

    useEffect(() => {
        fetch('/api/user/all')
            .then(response => {
                if (!response.ok) {
                    console.log(response);
                    throw new Error('Network response was not ok');
                }
                return response.json();
            })
            .then(data => {
                console.log(data);
                setUser(data);
            })
            .catch(error => console.error('Грешка при зареждане на потребители:', error));
    }, []);


    const handleEdit = (userId) => {
        window.location.href = `/admin-user-edit/${userId}`;
    };

    const handleDelete = async (userId) => {
        const confirmDelete = window.confirm("Сигурни ли сте, че искате да изтриете този потребител?");
        if (!confirmDelete) return;

        try {
            const response = await fetch(`/api/user/${userId}`, {
                method: "DELETE",
            });

            const data = await response.json();

            if (response.ok) {
                alert(data.message);
                window.location.reload();
            } else {
                alert(data.message);
            }
        } catch (error) {
            console.error("Грешка при изтриване:", error);
            alert("Грешка при връзката със сървъра!");
        }
    };

    const filteredUsers = users.filter(user =>
        user.name.toLowerCase().includes(searchName.toLowerCase()) &&
        user.email.toLowerCase().includes(searchEmail.toLowerCase()) &&
        roleTranslations[user.role].toLowerCase().includes(searchRole.toLowerCase())
    );

    return (
        <div className="management-page">
            <BackButton />
            <div className="header-bar">
                <img src={Logo} className="management-logo" alt="logo"/>
                <h2 className="management-page-title">Управление на потребители</h2>
            </div>

            <div className="search-bar">
                <input
                    type="text"
                    placeholder="Търси по име на потребител..."
                    value={searchName}
                    onChange={(e) => setSearchName(e.target.value)}
                />
                <input
                    type="text"
                    placeholder="Търси по имейл..."
                    value={searchEmail}
                    onChange={(e) => setSearchEmail(e.target.value)}
                />
                <input
                    type="text"
                    placeholder="Търси по роля на потребител..."
                    value={searchRole}
                    onChange={(e) => setSearchRole(e.target.value)}
                />
                <button
                    className="clear-filters-btn"
                    onClick={() => {
                        setSearchName("");
                        setSearchEmail("");
                        setSearchRole("");
                    }}
                >
                    Изчисти филтрите
                </button>
            </div>

            <table className="management-table">
                <thead>
                <tr>
                    <th>#</th>
                    <th>Име</th>
                    <th>Email</th>
                    <th>Телефонен номер</th>
                    <th>Роля</th>
                    <th>Редактиране</th>
                    <th>Изтриване</th>
                </tr>
                </thead>
                <tbody>
                {filteredUsers.map((user, index) => (
                    <tr key={user.id}>
                        <td>{index + 1}</td>
                        <td>{user.name}</td>
                        <td>{user.email}</td>
                        <td>{user.phone}</td>
                        <td>{roleTranslations[user.role] || user.role}</td>
                        <td>
                            <button className="edit-user-button" onClick={() => handleEdit(user.id)}
                                    aria-label="Редактиране">
                                <FaEdit/>
                            </button>
                        </td>
                        <td>
                            <button className="delete-user-button" onClick={() => handleDelete(user.id)}
                                    aria-label="Изтриване">
                                <FaTrash/>
                            </button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
}

export default AdminUserManagement;
