import React from 'react';
import './AdminHomePage.css';
import Logo from '../../../logo.svg';
import {Link} from "react-router-dom";
import {BiSolidUserAccount} from "react-icons/bi";
import {FiLogOut} from "react-icons/fi";

function AdminHomePage() {
    const customerName = localStorage.getItem('name');
    const adminId = localStorage.getItem('id');

    const handleGoToProfile = () => {
        localStorage.setItem("adminId", adminId);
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
                <p>Добре дошъл/a, {customerName}! </p>
                <div className="button-group button-group-admin">
                    <button className="profile-button" onClick={() => handleGoToProfile(true)}>
                        <BiSolidUserAccount/>
                    </button>
                    <Link to="/admin-studio-management">
                        <button className="button">Спа центрове</button>
                    </Link>
                    <Link to="/admin-user-management">
                        <button className="button">Потребители</button>
                    </Link>
                    <Link to="/admin-profession-management">
                        <button className="button">Професии</button>
                    </Link>
                    <button className="button logout-button" onClick={handleLogout}>
                        <FiLogOut/>
                    </button>
                </div>
            </header>
        </div>
    )
        ;
}

export default AdminHomePage;
