import React, { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { FaEdit, FaPlus, FaTrash } from "react-icons/fa";
import Logo from "../../../logo.svg";
import Select from 'react-select';
import {UserRole} from "../../../common/enum/UserRole";
import BackButton from "../../../common/components/BackButton";

function ReceptionistTreatmentManagement() {
    const navigate = useNavigate();
    const [treatments, setTreatments] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const [showCreateModal, setShowCreateModal] = useState(false);
    const [showEditModal, setShowEditModal] = useState(false);

    const [editingTreatment, setEditingTreatment] = useState(null);

    const [name, setName] = useState("");
    const [description, setDescription] = useState("");
    const [duration, setDuration] = useState("");
    const [price, setPrice] = useState("");
    const [specialists, setSpecialists] = useState([]);
    const [selectedSpecialists, setSelectedSpecialists] = useState([]);

    const spaStudioId = localStorage.getItem('spaStudioId');

    const fetchTreatments = useCallback(() => {
        fetch(`/api/treatment/all/studio/${spaStudioId}`)
            .then(res => res.json())
            .then(setTreatments)
            .catch(err => setError(err.message))
            .finally(() => setLoading(false));
    }, [spaStudioId]);

    const fetchSpecialists = useCallback(() => {
        fetch(`/api/user/specialists/${spaStudioId}`)
            .then(res => res.json())
            .then(setSpecialists)
            .catch(err => console.error(err));
    }, [spaStudioId]);

    useEffect(() => {
        fetchTreatments();
        fetchSpecialists();
    }, [fetchTreatments, fetchSpecialists]);

    const handleCreate = async () => {
        try {
            const response = await fetch("/api/treatment/create", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    name,
                    description,
                    duration,
                    price,
                    specialists: selectedSpecialists // изпращаме обектите
                }),
            });
            if (!response.ok) throw new Error("Грешка при създаване на лечение");
            alert("Лечението е създадено успешно!");
            setShowCreateModal(false);
            window.location.reload();
        } catch (err) {
            alert(err.message);
        }
    };

    const handleEdit = (treatment) => {
        setEditingTreatment(treatment);
        setName(treatment.name);
        setDescription(treatment.description);
        setDuration(treatment.duration);
        setPrice(treatment.price);
        setSelectedSpecialists(treatment.specialists || []);
        setShowEditModal(true);
    };

    const handleSave = async () => {
        try {
            const response = await fetch(`/api/treatment/${editingTreatment.id}`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    name,
                    description,
                    duration,
                    price,
                    specialists: selectedSpecialists
                }),
            });
            if (!response.ok) throw new Error("Грешка при редактиране");
            alert("Услугата е обновена успешно!");
            setShowEditModal(false);
            window.location.reload();
        } catch (err) {
            alert(err.message);
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm("Сигурни ли сте, че искате да изтриете тази услуга?")) return;
        try {
            const response = await fetch(`/api/treatment/${id}`, { method: "DELETE" });
            if (!response.ok) throw new Error("Грешка при изтриване");
            setTreatments(treatments.filter(s => s.id !== id));
        } catch (err) {
            alert(err.message);
        }
    };

    if (loading) return <p>Зареждане...</p>;
    if (error) return <p style={{ color: "red" }}>{error}</p>;

    const handleGoToStudio = () => {
        localStorage.setItem('spaStudioId', spaStudioId);
        navigate(`/studio-edit/${spaStudioId}`);

    };

    const handleGoToAppointments = () =>{
        localStorage.setItem('spaStudioId', spaStudioId);
        localStorage.setItem('userRole', UserRole.Receptionist);
        navigate('/appointment-booking');
    }

    const handleGoToSpecialists = () => {
        localStorage.setItem('spaStudioId', spaStudioId);
        navigate('/receptionist-specialist-management');
    }

    return (
        <div className="management-page">
            <BackButton />
            <div className="top-buttons">
                <button className="button" onClick={handleGoToStudio}>
                    Салон
                </button>
                <button className="button" onClick={handleGoToSpecialists}>
                    Специалисти
                </button>
                <button className="button" onClick={handleGoToAppointments}>
                    Резервации
                </button>
            </div>

            <div className="header-bar">
                <img src={Logo} className="management-logo" alt="logo"/>
                <h2>Лечения</h2>
                <button className="create-button" onClick={() => {
                    setName("");
                    setDescription("");
                    setDuration("");
                    setPrice("");
                    setSelectedSpecialists([]);
                    setShowCreateModal(true);
                }}>
                    <FaPlus/>
                </button>
            </div>

            <table className="management-table">
                <thead>
                <tr>
                    <th>Име</th>
                    <th>Описание</th>
                    <th>Продължителност (мин.)</th>
                    <th>Цена</th>
                    <th>Специалист</th>
                    <th>Редактиране</th>
                    <th>Изтриване</th>
                </tr>
                </thead>
                <tbody>
                {treatments.map((s) => (
                    <tr key={s.id}>
                        <td>{s.name}</td>
                        <td>{s.description}</td>
                        <td>{s.duration}</td>
                        <td>{s.price} лв.</td>
                        <td>
                            {s.specialists && s.specialists.length > 0
                                ? s.specialists.map(sp => sp.name).join(", ")
                                : "—"}
                        </td>
                        <td>
                            <button onClick={() => handleEdit(s)}><FaEdit/></button>
                        </td>
                        <td>
                            <button onClick={() => handleDelete(s.id)}><FaTrash/></button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>

            {showCreateModal && (
                <div className="popup-overlay">
                    <div className="popup-window">
                        <button className="popup-close" onClick={() => setShowCreateModal(false)}>×</button>
                        <h3>Нова услуга</h3>

                        <label>Име:
                            <input type="text" value={name} onChange={e => setName(e.target.value)}/>
                        </label>
                        <label>Описание:
                            <textarea value={description} onChange={e => setDescription(e.target.value)}/>
                        </label>
                        <label>Продължителност (мин.):
                            <input type="number" value={duration} onChange={e => setDuration(e.target.value)}/>
                        </label>
                        <label>Цена:
                            <input type="number" value={price} onChange={e => setPrice(e.target.value)}/>
                        </label>
                        <label>Специалист:
                            <Select
                                isMulti
                                options={specialists.map(sp => ({value: sp, label: sp.name}))}
                                value={selectedSpecialists.map(sp => ({value: sp, label: sp.name}))}
                                onChange={(selected) => setSelectedSpecialists(selected.map(s => s.value))}
                            />
                        </label>
                        {selectedSpecialists.length === 0 &&
                            <p className="error-message">Моля, изберете поне един специалист.</p>}
                        <button
                            onClick={handleCreate}
                            disabled={selectedSpecialists.length === 0}
                        >
                            Създай
                        </button>
                    </div>
                </div>
            )}

            {showEditModal && (
                <div className="popup-overlay">
                    <div className="popup-window">
                        <button className="popup-close" onClick={() => setShowEditModal(false)}>×</button>
                        <h3>Редакция на услуга</h3>

                        <label>Име:
                            <input type="text" value={name} onChange={e => setName(e.target.value)}/>
                        </label>
                        <label>Описание:
                            <textarea value={description} onChange={e => setDescription(e.target.value)}/>
                        </label>
                        <label>Продължителност (мин.):
                            <input type="number" value={duration} onChange={e => setDuration(e.target.value)}/>
                        </label>
                        <label>Цена:
                            <input type="number" value={price} onChange={e => setPrice(e.target.value)}/>
                        </label>
                        <label>Специалист:
                            <Select
                                isMulti
                                options={specialists
                                    .filter(sp => !selectedSpecialists.some(sel => sel.id === sp.id))
                                    .map(sp => ({value: sp, label: sp.name}))
                                }
                                value={selectedSpecialists.map(sp => ({value: sp, label: sp.name}))}
                                onChange={(selected) => setSelectedSpecialists(selected.map(s => s.value))}
                            />
                        </label>
                        {selectedSpecialists.length === 0 &&
                            <p style={{color: "red"}}>Моля, изберете поне един специалист.</p>}
                        <button
                            onClick={handleSave}
                            disabled={selectedSpecialists.length === 0}
                        >
                            Запази
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
}

export default ReceptionistTreatmentManagement;
