import React, { useEffect, useState } from 'react';
import { FaPlus, FaTrash } from 'react-icons/fa';
import Logo from '../../../logo.svg';
import BackButton from "../../../common/components/BackButton";

function AdminProfessionManagement() {
    const [professions, setProfessions] = useState([]);
    const [searchName, setSearchName] = useState("");
    const [newProfessionName, setNewProfessionName] = useState("");
    const [showModal, setShowModal] = useState(false);

    useEffect(() => {
        fetchProfessions();
    }, []);

    const fetchProfessions = () => {
        fetch('/api/profession/all')
            .then(res => res.ok ? res.json() : Promise.reject('Error'))
            .then(data => setProfessions(data))
            .catch(err => console.error(err));
    };

    const handleDelete = async (professionId) => {
        if (!window.confirm("Сигурни ли сте, че искате да изтриете тази професия?")) return;
        try {
            const response = await fetch(`/api/profession/${professionId}`, { method: "DELETE" });
            const data = await response.json().catch(() => ({}));
            if (response.ok) {
                alert(data.message || "Професията беше изтрита успешно!");
                fetchProfessions();
            } else {
                alert(data.message || "Грешка при изтриване!");
            }
        } catch (err) {
            console.error(err);
            alert("Грешка при връзката със сървъра!");
        }
    };

    const handleAddProfession = async (e) => {
        e.preventDefault();
        if (!newProfessionName.trim()) {
            alert("Моля, въведете име на професия!");
            return;
        }

        try {
            const response = await fetch('/api/profession/', {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ name: newProfessionName })
            });
            const data = await response.json();
            if (response.ok) {
                alert(data.message || "Професията беше добавена успешно!");
                setNewProfessionName("");
                setShowModal(false);
                fetchProfessions();
            } else {
                alert(data.message || "Грешка при добавяне!");
            }
        } catch (err) {
            console.error(err);
            alert("Грешка при връзката със сървъра!");
        }
    };

    const filteredProfessions = professions.filter(p =>
        p.name.toLowerCase().includes(searchName.toLowerCase())
    );

    return (
        <div className="management-page">
            <BackButton />
            <div className="header-bar">
                <img src={Logo} className="management-logo" alt="logo" />
                <h2 className="page-title">Управление на професии</h2>
                <button className="create-button" onClick={() => setShowModal(true)}>
                    <FaPlus />
                </button>
            </div>

            <div className="search-bar">
                <input
                    type="text"
                    placeholder="Търси по име на професия..."
                    value={searchName}
                    onChange={e => setSearchName(e.target.value)}
                />
                <button className="clear-filters-btn" onClick={() => setSearchName("")}>Изчисти филтрите</button>
            </div>

            <table className="management-table">
                <thead>
                <tr>
                    <th>#</th>
                    <th>Име</th>
                    <th>Изтриване</th>
                </tr>
                </thead>
                <tbody>
                {filteredProfessions.map((profession, index) => (
                    <tr key={profession.id}>
                        <td>{index + 1}</td>
                        <td>{profession.name}</td>
                        <td>
                            <button className="delete-profession-button" onClick={() => handleDelete(profession.id)}>
                                <FaTrash />
                            </button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>

            {showModal && (
                <div className="popup-overlay">
                    <div className="popup-window">
                        <button className="popup-close" onClick={() => setShowModal(false)}>×</button>
                        <h3>Създаване на професия</h3>
                        <form onSubmit={handleAddProfession}>
                            <input
                                type="text"
                                placeholder="Въведете име на професия..."
                                value={newProfessionName}
                                onChange={(e) => setNewProfessionName(e.target.value)}
                                autoFocus
                            />
                            <button type="submit">Създай</button>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}

export default AdminProfessionManagement;
