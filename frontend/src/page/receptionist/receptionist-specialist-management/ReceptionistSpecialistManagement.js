import React, {useEffect, useState} from 'react';
import {FaEdit, FaTrash, FaPlus} from 'react-icons/fa';
import { AiFillSchedule } from "react-icons/ai";
import Logo from '../../../logo.svg';
import {Link} from "react-router-dom";
import { useNavigate } from "react-router-dom";
import {UserRole} from "../../../common/enum/UserRole";
import BackButton from "../../../common/components/BackButton";

function ReceptionistSpecialistManagement() {
    const [specialists, setSpecialist] = useState([]);
    const [searchName, setSearchName] = useState("");
    const [searchEmail, setSearchEmail] = useState("");
    const [searchProfession, setSearchProfession] = useState("");
    const navigate = useNavigate();

        const spaStudioId = localStorage.getItem('spaStudioId')

    useEffect(() => {
            const currentSpaStudioId = localStorage.getItem('spaStudioId')
            fetch(`/api/user/specialists/${currentSpaStudioId}`)
            .then(response => {
                if (!response.ok) {
                    console.log(response);
                    throw new Error('Network response was not ok');
                }
                return response.json();
            })
            .then(data => {
                console.log(data);
                setSpecialist(data);
            })
            .catch(error => console.error('Грешка при зареждане на специалисти:', error));
    }, []);


    const handleEdit = (specialistId) => {
        window.location.href = `/receptionist-specialist-edit/${specialistId}`;
    };

    const handleSchedule = (specialistId) => {
        window.location.href = `/schedule-management/${specialistId}`;
    };

    const handleDelete = async (specialistId) => {
        const confirmDelete = window.confirm("Сигурни ли сте, че искате да изтриете този потребител?");
        if (!confirmDelete) return;

        try {
            const response = await fetch(`/api/user/${specialistId}`, {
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

    const filteredSpecialists = specialists.filter(specialist =>
        specialist.name.toLowerCase().includes(searchName.toLowerCase()) &&
        specialist.email.toLowerCase().includes(searchEmail.toLowerCase()) &&
        specialist.profession.toLowerCase().includes(searchProfession.toLowerCase())
    );

    const handleGoToStudio = () => {
        localStorage.setItem('spaStudioId', spaStudioId);
        navigate(`/studio-edit/${spaStudioId}`);
    };
    const handleGoToServices = () => {
        localStorage.setItem('spaStudioId', spaStudioId);
        navigate('/receptionist-treatment-management');
    }

    const handleGoToAppointments = () =>{
        localStorage.setItem('spaStudioId', spaStudioId);
        localStorage.setItem('userRole', UserRole.Receptionist);
        navigate('/appointment-booking');
    }

    return (
        <div className="management-page">
            <BackButton />
            <div className="top-buttons">
                <button className="button" onClick={handleGoToStudio}>
                    Спа център
                </button>
                <button className="button" onClick={handleGoToServices}>
                    Лечения
                </button>
                <button className="button" onClick={handleGoToAppointments}>
                    Резервации
                </button>
            </div>
            <div className="header-bar">
                <img src={Logo} className="management-logo" alt="logo"/>
                <h2 className="management-page-title">Управление на специалисти</h2>
                <Link to="/receptionist-specialist-create">
                    <button className="create-button" aria-label="Създай нов специалист">
                        <FaPlus/>
                    </button>
                </Link>
            </div>

            <div className="search-bar">
                <input
                    type="text"
                    placeholder="Търси по име..."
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
                    placeholder="Търси по професия..."
                    value={searchProfession}
                    onChange={(e) => setSearchProfession(e.target.value)}
                />
                <button
                    className="clear-filters-btn"
                    onClick={() => {
                        setSearchName("");
                        setSearchEmail("");
                        setSearchProfession("");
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
                    <th>Професия</th>
                    <th>График</th>
                    <th>Редактиране</th>
                    <th>Изтриване</th>
                </tr>
                </thead>
                <tbody>
                {filteredSpecialists.map((specialist, index) => (
                    <tr key={specialist.id}>
                        <td>{index + 1}</td>
                        <td>{specialist.name}</td>
                        <td>{specialist.email}</td>
                        <td>{specialist.phone}</td>
                        <td>{specialist.profession}</td>
                        <td>
                            <button className="user-schedule-button" onClick={() => handleSchedule(specialist.id)}
                                    aria-label="График">
                                <AiFillSchedule/>
                            </button>
                        </td>
                        <td>
                            <button className="edit-user-button" onClick={() => handleEdit(specialist.id)}
                                    aria-label="Редактиране">
                                <FaEdit/>
                            </button>
                        </td>
                        <td>
                            <button className="delete-user-button" onClick={() => handleDelete(specialist.id)}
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

export default ReceptionistSpecialistManagement;
