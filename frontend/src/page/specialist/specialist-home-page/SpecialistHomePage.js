import React from 'react';
import './SpecialistHomePage.css';
import Logo from '../../../logo.svg';
import {BiSolidUserAccount} from "react-icons/bi";
import {FiLogOut} from "react-icons/fi";

function SpecialistHomePage() {
    const specialistName = localStorage.getItem('name');
    const specialistId = localStorage.getItem('id');

    const handleGoToSchedule = () =>{
        window.location.href = `/schedule-management/${specialistId}`;
    };

    const handleGoToAppointment = () =>{
        localStorage.setItem("specialistName", specialistName);
        window.location.href = `/specialist-appointment-management/${specialistId}`;
    };

    const handleGoToProfile = () =>{
        localStorage.setItem("specialistId", specialistId);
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
                <p>Добре дошъл, {specialistName}! </p>
                <div className="button-group button-group-specialist">
                    <button className="button profile-button" onClick={() => handleGoToProfile(true)}>
                        <BiSolidUserAccount/>
                    </button>
                    <button className="button" onClick={handleGoToAppointment}>Резервации</button>
                    <button className="button" onClick={handleGoToSchedule}>График</button>
                    <button className="button logout-button" onClick={handleLogout}>
                        <FiLogOut/>
                    </button>
                </div>
            </header>
        </div>
    );
}

export default SpecialistHomePage;
