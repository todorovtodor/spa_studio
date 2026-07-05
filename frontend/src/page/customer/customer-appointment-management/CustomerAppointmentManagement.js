import React, { useCallback, useEffect, useState } from "react";
import { format, parseISO, startOfMonth, endOfMonth, startOfWeek, endOfWeek, addDays, isSameMonth, isSameDay } from "date-fns";
import Logo from "../../../logo.svg";
import { useParams } from "react-router-dom";
import "./CustomerAppointmentManagement.css";
import BackButton from "../../../common/components/BackButton";

function CustomerAppointmentManagement() {
    const [reservations, setReservations] = useState([]);
    const [loading, setLoading] = useState(false);
    const [currentMonth, setCurrentMonth] = useState(new Date());
    const { customerId } = useParams();

    const statusTranslations = {
        "PENDING": "Изчакваща",
        "REJECTED": "Отказана",
        "APPROVED": "Потвърдена",
        "CANCELLED": "Отменена"
    };

    const fetchAppointments = useCallback(async () => {
        setLoading(true);
        try {
            const response = await fetch(`/api/appointment/customer/${customerId}`);
            const data = await response.json();
            setReservations(data);
        } catch (err) {
            alert("Грешка при зареждане на резервации: " + err.message);
        } finally {
            setLoading(false);
        }
    }, [customerId]);

    useEffect(() => {
        fetchAppointments();
    }, [currentMonth, fetchAppointments]);

    const monthStart = startOfMonth(currentMonth);
    const monthEnd = endOfMonth(currentMonth);
    const startDate = startOfWeek(monthStart, { weekStartsOn: 1 }); // понеделник
    const endDate = endOfWeek(monthEnd, { weekStartsOn: 1 });

    const days = [];
    let day = startDate;
    while (day <= endDate) {
        days.push(day);
        day = addDays(day, 1);
    }

    const nextMonth = () => setCurrentMonth(prev => addDays(endOfMonth(prev), 1));
    const prevMonth = () => setCurrentMonth(prev => addDays(startOfMonth(prev), -1));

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
        <div className="customer-management-page">
            <BackButton />
            <div className="header-bar">
                <img src={Logo} className="management-logo" alt="logo" />
                <h2 className="management-page-title">Моите резервации</h2>
            </div>

            <div className="navigation">
                <button className="navigation-button" onClick={prevMonth}>⬅</button>
                <span className="month-title">{format(currentMonth, "MMMM yyyy")}</span>
                <button className="navigation-button" onClick={nextMonth}>➡</button>
            </div>

            <div className="calendar-grid">
                {["Пн","Вт","Ср","Чт","Пт","Сб","Нд"].map((d, idx) => (
                    <div key={idx} className="calendar-header">{d}</div>
                ))}

                {days.map((dayItem, idx) => {
                    const dayReservations = reservations
                        .filter(res => isSameDay(parseISO(res.startDateTime), dayItem))
                        .sort((a, b) => new Date(a.startDateTime) - new Date(b.startDateTime));
                    return (
                        <div key={idx} className={`calendar-cell ${isSameMonth(dayItem, currentMonth) ? "" : "disabled"}`}>
                            <div className="day-number">{format(dayItem, "d")}</div>
                            {dayReservations.map((res, i) => (
                                <div key={i}
                                     className="reservation-card">
                                    <p><strong>Услуга:</strong> {res.serviceName}</p>
                                    <p><strong>Спа център:</strong> {res.spaStudioName}</p>
                                    <p><strong>Специалист:</strong> {res.specialistName}</p>
                                    <p><strong>Час:</strong> {format(parseISO(res.startDateTime), "HH:mm")}</p>
                                    <p>
                                        <strong>Статус:</strong>{" "}
                                        <span className={
                                            res.status === "APPROVED" ? "status-approved" :
                                                res.status === "REJECTED" ? "status-rejected" :
                                                    res.status === "CANCELLED" ? "status-cancelled" :
                                                        "status-pending"
                                        }>
                                            {statusTranslations[res.status] || res.status}
                                        </span>
                                    </p>
                                    {(res.status === "PENDING" || res.status === "APPROVED") && parseISO(res.startDateTime) > new Date() && (
                                        <div className="status-buttons">
                                            <button onClick={() => handleStatusChange(res.id, "CANCELLED")}>Отмени
                                            </button>
                                        </div>
                                    )}
                                </div>
                            ))}
                        </div>
                    )
                })}
            </div>

            {loading && <p>Зареждане...</p>}
            {!loading && reservations.length === 0 && <p>Нямате резервации за този месец</p>}
        </div>
    );
}

export default CustomerAppointmentManagement;
