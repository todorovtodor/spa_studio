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
import RequireRole from "../../common/components/RequireRole";
import {UserRole} from "../../common/enum/UserRole";

const {Admin, Customer, Specialist, Receptionist} = UserRole;
const guard = (roles, element) => <RequireRole roles={roles}>{element}</RequireRole>;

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
                <Route path="/studio-edit/:id" element={guard([Admin, Receptionist], <StudioEdit/>)}/>
                <Route path="/schedule-management/:specialistId" element={guard([Admin, Receptionist, Specialist], <ScheduleManagement/>)}/>
                <Route path="/appointment-booking" element={guard([Customer, Receptionist], <AppointmentBooking/>)}/>
                <Route path="/admin-home-page" element={guard([Admin], <AdminHomePage/>)}/>
                <Route path="/admin-studio-management" element={guard([Admin], <AdminStudioManagement/>)}/>
                <Route path="/admin-studio-create" element={guard([Admin], <AdminCreateStudioPage/>)}/>
                <Route path="/admin-user-management" element={guard([Admin], <AdminUserManagement/>)}/>
                <Route path="/admin-user-edit/:id" element={guard([Admin], <AdminUserEdit/>)}/>
                <Route path="/admin-profession-management" element={guard([Admin], <AdminProfessionManagement/>)}/>
                <Route path="/receptionist-home-page" element={guard([Receptionist], <ReceptionistHomePage/>)}/>
                <Route path="/receptionist-specialist-management" element={guard([Receptionist], <ReceptionistSpecialistManagement/>)}/>
                <Route path="/receptionist-specialist-edit/:id" element={guard([Receptionist], <ReceptionistSpecialistEdit/>)}/>
                <Route path="/receptionist-specialist-create" element={guard([Receptionist], <ReceptionistCreateSpecialist/>)}/>
                <Route path="/receptionist-treatment-management" element={guard([Receptionist], <ReceptionistTreatmentManagement/>)}/>
                <Route path="/specialist-home-page" element={guard([Specialist], <SpecialistHomePage/>)}/>
                <Route path="/specialist-appointment-management/:specialistId" element={guard([Specialist], <SpecialistAppointmentManagement/>)}/>
                <Route path="/customer-home-page" element={guard([Customer], <CustomerHomePage/>)}/>
                <Route path="/customer-appointment-management/:customerId" element={guard([Customer], <CustomerAppointmentManagement/>)}/>
                <Route path="/profile-management" element={guard([Admin, Customer, Specialist, Receptionist], <ProfileManagement/>)}/>
                <Route path="/reset-password" element={<ResetPassword/>}/>
            </Routes>
        </Router>
    );
}

export default HomePage;
