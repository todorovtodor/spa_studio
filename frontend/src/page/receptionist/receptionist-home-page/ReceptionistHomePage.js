import React, { useEffect, useState } from 'react';
import './ReceptionistHomePage.css';
import Logo from '../../../logo.svg';
import { useNavigate } from "react-router-dom";
import {UserRole} from "../../../common/enum/UserRole";
import {BiSolidUserAccount} from "react-icons/bi";
import {FiLogOut} from "react-icons/fi";

function ReceptionistHomePage() {
    const receptionistName = localStorage.getItem('name');
    const receptionistId = localStorage.getItem('id');

    const [user, setUser] = useState(null);
    const navigate = useNavigate();

    useEffect(() => {
        if (!receptionistId) return;

        fetch(`/api/user/${receptionistId}`)
            .then(res => {
                if (!res.ok) {
                    throw new Error("Грешка при зареждане на потребителя");
                }
                return res.json();
            })
            .then(data => setUser(data))
            .catch(err => {
                console.error("Грешка:", err);
                alert("Неуспешно зареждане на данните за потребителя.");
            });
    }, [receptionistId]);

    const handleGoToStudio = () => {
        if (user?.spaStudioId) {
            navigate(`/studio-edit/${user.spaStudioId}`);
        } else {
            alert("Не е намерен спа център за този потребител!");
        }
    };

    const handleGoToSpecialists = () =>{
        localStorage.setItem('spaStudioId', user.spaStudioId);
        navigate('/receptionist-specialist-management');
    }

    const handleGoToServices = () =>{
        localStorage.setItem('spaStudioId', user.spaStudioId);
        navigate('/receptionist-treatment-management');
    }

    const handleGoToAppointments = () =>{
        localStorage.setItem('spaStudioId', user.spaStudioId);
        localStorage.setItem('userRole', UserRole.Receptionist);
        navigate('/appointment-booking');
    }

    const handleGoToProfile = () =>{
        localStorage.setItem("receptionistId", receptionistId);
        window.location.href = `/profile-management`;
    };

    const handleLogout = () => {
        localStorage.clear();
        window.location.href = "/";
    };

    return (
        <div className="App">
            <header className="App-header">
                <img src={Logo} className="logo" alt="logo"/>
                <p>Добре дошъл/a, {receptionistName}! </p>
                <div className="button-group button-group-receptionist">
                    <button className="button profile-button" onClick={() => handleGoToProfile(true)}>
                        <BiSolidUserAccount/>
                    </button>
                    <button className="button" onClick={handleGoToStudio}>
                        Салон
                    </button>
                    <button className="button" onClick={handleGoToSpecialists}>
                        Специалисти
                    </button>
                    <button className="button" onClick={handleGoToServices}>
                        Услуги
                    </button>
                    <button className="button" onClick={handleGoToAppointments}>
                        Резервации
                    </button>
                    <button className="button logout-button" onClick={handleLogout}>
                        <FiLogOut/>
                    </button>
                </div>
            </header>
        </div>
    )
        ;
}

export default ReceptionistHomePage;
