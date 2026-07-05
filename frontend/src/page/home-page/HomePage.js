import React from 'react';
import {BrowserRouter as Router, Link, Route, Routes} from 'react-router-dom';
import './HomePage.css';
import Logo from '../../logo.svg';
import LoginPage from '../login/LoginPage.jsx';
import RegisterPage from '../register/RegisterPage.jsx';
import CustomerHomePage from "../customer/customer-home-page/CustomerHomePage";
import SpecialistHomePage from "../specialist/specialist-home-page/SpecialistHomePage";
import ReceptionistHomePage from "../receptionist/receptionist-home-page/ReceptionistHomePage";
import AdminHomePage from "../admin/admin-home-page/AdminHomePage";
import AdminStudioManagement from "../admin/admin-studio-management/AdminStudioManagement";
import AdminCreateStudioPage from "../admin/admin-studio-create/AdminCreateStudioPage";
import StudioEdit from "../studio-edit/StudioEdit";
import AdminUserManagement from "../admin/admin-user-managment/AdminUserManagement";
import AdminUserEdit from "../admin/admin-user-edit/AdminUserEdit";
import AdminProfessionManagement from "../admin/admin-profession-management/AdminProfessionManagement";
import ReceptionistSpecialistManagement from "../receptionist/receptionist-specialist-management/ReceptionistSpecialistManagement";
import ReceptionistSpecialistEdit from "../receptionist/receptionist-specialist-edit/ReceptionistSpecialistEdit";
import ReceptionistCreateSpecialist from "../receptionist/receptionist-specialist-create/ReceptionistCreateSpecialist";
import ScheduleManagement from "../schedule-management/ScheduleManagement";
import ReceptionistTreatmentManagement from "../receptionist/receptionist-treatment-management/ReceptionistTreatmentManagement";
import AppointmentBooking from "../appointment-booking/AppointmentBooking";
import SpecialistAppointmentManagement from "../specialist/specialist-appointment-management/SpecialistAppointmentManagement";
import CustomerAppointmentManagement from "../customer/customer-appointment-management/CustomerAppointmentManagement";
import ProfileManagement from "../profile-management/ProfileManagement";
import ResetPassword from "../reset-password/ResetPassword";

function Home() {
    return (
        <div className="App">
            <header className="App-header">
                <img src={Logo} className="logo" alt="logo"/>
                <p>Твоето спокойствие е само на един клик разстояние!</p>
                <div className="button-group button-group-home">
                    <Link to="/login">
                        <button className="button">Влез</button>
                    </Link>
                    <Link to="/register">
                        <button className="button">Регистрирай се</button>
                    </Link>
                </div>
            </header>
        </div>
    );
}

function HomePage() {
    return (
        <Router>
            <Routes>
                <Route path="/" element={<Home/>}/>
                <Route path="/login" element={<LoginPage/>}/>
                <Route path="/register" element={<RegisterPage/>}/>
                <Route path="/studio-edit/:id" element={<StudioEdit/>}/>
                <Route path="/schedule-management/:specialistId" element={<ScheduleManagement/>}/>
                <Route path="/appointment-booking" element={<AppointmentBooking/>}/>
                <Route path="/admin-home-page" element={<AdminHomePage/>}/>
                <Route path="/admin-studio-management" element={<AdminStudioManagement/>}/>
                <Route path="/admin-studio-create" element={<AdminCreateStudioPage/>}/>
                <Route path="/admin-user-management" element={<AdminUserManagement/>}/>
                <Route path="/admin-user-edit/:id" element={<AdminUserEdit/>}/>
                <Route path="/admin-profession-management" element={<AdminProfessionManagement/>}/>
                <Route path="/receptionist-home-page" element={<ReceptionistHomePage/>}/>
                <Route path="/receptionist-specialist-management" element={<ReceptionistSpecialistManagement/>}/>
                <Route path="/receptionist-specialist-edit/:id" element={<ReceptionistSpecialistEdit/>}/>
                <Route path="/receptionist-specialist-create" element={<ReceptionistCreateSpecialist/>}/>
                <Route path="/receptionist-treatment-management" element={<ReceptionistTreatmentManagement/>}/>
                <Route path="/specialist-home-page" element={<SpecialistHomePage/>}/>
                <Route path="/specialist-appointment-management/:specialistId" element={<SpecialistAppointmentManagement/>}/>
                <Route path="/customer-home-page" element={<CustomerHomePage/>}/>
                <Route path="/customer-appointment-management/:customerId" element={<CustomerAppointmentManagement/>}/>
                <Route path="/profile-management" element={<ProfileManagement/>}/>
                <Route path="/reset-password" element={<ResetPassword/>}/>
            </Routes>
        </Router>
    );
}

export default HomePage;
