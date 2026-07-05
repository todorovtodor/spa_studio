import React, {useCallback, useEffect, useState} from "react";
import {useParams} from "react-router-dom";
import {addDays, format, parseISO, subDays} from "date-fns";
import Logo from "../../../logo.svg";
import './SpecialistAppointmentManagement.css'
import { bg } from 'date-fns/locale';
import BackButton from "../../../common/components/BackButton";

function SpecialistAppointmentManagement() {
    const {specialistId} = useParams();
    const [reservations, setReservations] = useState([]);
    const [loading, setLoading] = useState(false);
    const specialistName = localStorage.getItem('specialistName');

    const [currentStartDay, setCurrentStartDay] = useState(new Date()); // започваме от днес

    const currentEndDay = addDays(currentStartDay, 2); // днес + 2 дни

    const filteredReservations = reservations
        .filter(res => {
            const startDate = parseISO(res.startDateTime);
            return startDate >= currentStartDay && startDate <= currentEndDay;
        })
        .sort((a, b) => new Date(a.startDateTime) - new Date(b.startDateTime));

    const statusTranslations = {
        "PENDING": "Изчакваща",
        "REJECTED": "Отказана",
        "APPROVED": "Потвърдена",
        "CANCELLED": "Отменена"
    };

    const fetchAppointments = useCallback(async () => {
        setLoading(true);
        try {
            const response = await fetch(`/api/appointment/specialist/${specialistId}`);
            const data = await response.json();
            setReservations(data);
        } catch (err) {
            alert("Грешка при зареждане на резервации: " + err.message);
        } finally {
            setLoading(false);
        }
    }, [specialistId]);

    useEffect(() => {
        fetchAppointments();
    }, [fetchAppointments, currentStartDay]);

    const handleStatusChange = async (appointmentId, newStatus) => {
        try {
            const response = await fetch(`/api/appointment/${appointmentId}/status`, {
                method: "PATCH",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify(newStatus),
            });

            if (response.ok) {
                fetchAppointments();
            } else {
                const err = await response.json();
                alert(err.message || "Грешка при промяна на статуса");
            }
        } catch (err) {
            alert("Грешка: " + err.message);
        }
    };

    return (
        <div className="management-page">
            <BackButton />
            <div className="header-bar">
                <img src={Logo} className="management-logo" alt="logo"/>
                <h2 className="management-page-title">Резервации на специалист {specialistName}</h2>
            </div>

            <div className="week-actions">
                <div className="navigation">
                    <button
                        className="navigation-button"
                        onClick={() => setCurrentStartDay(prev => subDays(prev, 3))}
                    >
                        ⬅
                    </button>
                    <span>
                        {format(currentStartDay, "dd.MM.yyyy")} - {format(currentEndDay, "dd.MM.yyyy")}
                    </span>
                    <button
                        className="navigation-button"
                        onClick={() => setCurrentStartDay(prev => addDays(prev, 3))}
                    >
                        ➡
                    </button>
                </div>
            </div>

            <div className="results">
                {loading && <p>Зареждане...</p>}
                {!loading && filteredReservations.length === 0 && <p>Няма резервации</p>}

                {!loading && (
                    <div className="week-grid-specialist">
                        {Array.from({length: 3}).map((_, i) => {
                            const day = addDays(currentStartDay, i);

                            const dayReservations = filteredReservations.filter(
                                res => format(parseISO(res.startDateTime), "yyyy-MM-dd") === format(day, "yyyy-MM-dd")
                            );

                            return (
                                <div key={i} className="day-block-specialist">
                                    <h4>{format(day, "EEEE dd.MM", {locale: bg})}</h4>
                                    <div className="slots-container">
                                        {dayReservations.length === 0 ? (
                                            <p className="no-slots">Няма резервации</p>
                                        ) : (
                                            dayReservations.map((res, idx) => (
                                                <div key={idx} className="reservation-card">
                                                    <p><strong>Име:</strong> {res.customerName}</p>
                                                    <p><strong>Телефон:</strong> {res.customerPhone} </p>
                                                    <p><strong>Услуга:</strong> {res.serviceName}</p>
                                                    <p>
                                                        <strong>Час:</strong>
                                                        {format(parseISO(res.startDateTime), "HH:mm")} -
                                                        {format(parseISO(res.endDateTime), "HH:mm")}
                                                    </p>
                                                    <p>
                                                        <strong>Статус:</strong>{" "}
                                                        <span
                                                            className={
                                                                res.status === "APPROVED"
                                                                    ? "status-approved"
                                                                    : res.status === "REJECTED"
                                                                        ? "status-rejected"
                                                                    : res.status === "CANCELLED"
                                                                        ? "status-cancelled"
                                                                        : ""
                                                            }
                                                        >
    {statusTranslations[res.status] || res.status}
  </span>
                                                    </p>
                                                    {res.status === "PENDING" && parseISO(res.startDateTime) > new Date() && (
                                                        <div className="status-buttons">
                                                            <button
                                                                onClick={() => handleStatusChange(res.id, "APPROVED")}>Потвърди
                                                            </button>
                                                            <button
                                                                onClick={() => handleStatusChange(res.id, "REJECTED")}>Откажи
                                                            </button>
                                                        </div>
                                                    )}
                                                </div>
                                            ))
                                        )}
                                    </div>
                                </div>
                            );
                        })}
                    </div>
                )}
            </div>
        </div>
    );
}

export default SpecialistAppointmentManagement;
