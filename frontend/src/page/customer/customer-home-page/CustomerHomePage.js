import React from 'react';
import './CustomerHomePage.css';
import Logo from '../../../logo.svg';
import {UserRole} from "../../../common/enum/UserRole";
import {BiSolidUserAccount} from "react-icons/bi";
import {FiLogOut} from "react-icons/fi";

function CustomerHomePage() {
    const customerName = localStorage.getItem('name');
    const customerId = localStorage.getItem('id');

    const handleGoToAppointment = () =>{
        localStorage.setItem("customerName", customerName);
        window.location.href = `/customer-appointment-management/${customerId}`;
    };

    const handleGoToMakeAppointment = () =>{
        localStorage.setItem("customerName", customerName);
        localStorage.setItem('userRole', UserRole.Customer);
        localStorage.setItem("customerId", customerId);
        window.location.href = `/appointment-booking`;
    };

    const handleGoToProfile = () =>{
        localStorage.setItem("customerId", customerId);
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
                <div className="button-group button-group-customer">
                    <button className="button profile-button" onClick={() => handleGoToProfile(true)}>
                        <BiSolidUserAccount/>
                    </button>
                    <button className="button" onClick={handleGoToMakeAppointment}>Запази си час</button>
                    <button className="button" onClick={handleGoToAppointment}>Резервации</button>
                    <button className="button logout-button" onClick={handleLogout}>
                        <FiLogOut/>
                    </button>
                </div>
            </header>
        </div>
    )
        ;
}

export default CustomerHomePage;
