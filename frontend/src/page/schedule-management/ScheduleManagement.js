import React, { useEffect, useState } from "react";
import {
    format,
    parseISO,
    startOfMonth,
    endOfMonth,
    startOfWeek,
    endOfWeek,
    addDays,
    isSameMonth,
    isSameDay,
    addMonths,
    subMonths,
    isBefore,
} from "date-fns";
import { useParams } from "react-router-dom";
import { FaEdit, FaPlus, FaTrash, FaChevronLeft, FaChevronRight } from "react-icons/fa";
import TimePicker from "react-time-picker";
import 'react-time-picker/dist/TimePicker.css';
import 'react-clock/dist/Clock.css';
import BackButton from "../../common/components/BackButton";
import Logo from "../../logo.svg";
import "./ScheduleManagement.css"

function ScheduleManagement() {
    const { specialistId } = useParams();
    const [schedules, setSchedules] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const [editingSchedule, setEditingSchedule] = useState(null);
    const [editedStartTime, setEditedStartTime] = useState("");
    const [editedEndTime, setEditedEndTime] = useState("");
    const [showUpdateModal, setShowUpdateModal] = useState(false);
    const [showCreateModal, setShowCreateModal] = useState(false);

    const [startDate, setStartDate] = useState("");
    const [endDate, setEndDate] = useState("");
    const [startTime, setStartTime] = useState("09:00");
    const [endTime, setEndTime] = useState("17:00");

    const [currentMonth, setCurrentMonth] = useState(new Date());
    const [specialistName, setSpecialistName] = useState("");

    useEffect(() => {
        const fetchSpecialist = async () => {
            try {
                const response = await fetch(`/api/user/${specialistId}`);
                if (!response.ok) throw new Error("Грешка при зареждане на специалиста");
                const data = await response.json();
                setSpecialistName(data.name);
            } catch (err) {
                console.error(err);
            }
        };
        fetchSpecialist();
    }, [specialistId]);

    useEffect(() => {
        const fetchSchedules = async () => {
            try {
                const response = await fetch(`/api/schedule/${specialistId}`);
                if (!response.ok) throw new Error("Грешка при зареждане на графика");
                const data = await response.json();
                setSchedules(data);
            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };
        fetchSchedules();
    }, [specialistId]);

    const monthStart = startOfMonth(currentMonth);
    const monthEnd = endOfMonth(currentMonth);
    const startDateCalendar = startOfWeek(monthStart, { weekStartsOn: 1 });
    const endDateCalendar = endOfWeek(monthEnd, { weekStartsOn: 1 });

    const days = [];
    let day = startDateCalendar;
    while (day <= endDateCalendar) {
        days.push(day);
        day = addDays(day, 1);
    }

    const handleEdit = (schedule) => {
        setEditingSchedule(schedule);
        setEditedStartTime(schedule.startTime);
        setEditedEndTime(schedule.endTime);
        setShowUpdateModal(true);
    };

    const handleSave = async () => {
        try {
            const response = await fetch(`/api/schedule/${editingSchedule.id}`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    ...editingSchedule,
                    startTime: editedStartTime,
                    endTime: editedEndTime,
                }),
            });
            const data = await response.json();
            if (response.ok) {
                alert(data.message);
                setEditingSchedule(null);
                setShowUpdateModal(false);
                window.location.reload();
            } else {
                alert(data.message);
            }
        } catch (err) {
            setError(err.message);
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm("Сигурни ли сте, че искате да изтриете този график?")) return;
        try {
            const response = await fetch(`/api/schedule/${id}`, { method: "DELETE" });

            const data = await response.json().catch(() => null); // ако няма json, да не хвърли грешка

            if (!response.ok) {
                throw new Error(data?.message || "Грешка при изтриване");
            }

            setSchedules(schedules.filter(s => s.id !== id));
            alert(data?.message || "Графикът беше изтрит успешно!");
        } catch (err) {
            alert(err.message);
        }
    };


    const handleGenerateSchedule = async () => {
        if (!startDate || !endDate) {
            alert("Моля, изберете период за графика!");
            return;
        }
        const newSchedules = [];
        let d = parseISO(startDate);
        while (d <= parseISO(endDate)) {
            newSchedules.push({
                date: format(d, "yyyy-MM-dd"),
                startTime,
                endTime,
                specialistId
            });
            d = addDays(d, 1);
        }

        try {
            const response = await fetch(`/api/schedule/${specialistId}`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(newSchedules),
            });
            const result = await response.json();
            if (response.ok) {
                alert(result.message || "Графикът е създаден успешно!");
                setShowCreateModal(false);
                window.location.reload();
            } else {
                alert(result.message || "Грешка при записване на графика");
            }
        } catch (err) {
            alert("Възникна грешка: " + err.message);
        }
    };

    const prevMonth = () => setCurrentMonth(subMonths(currentMonth, 1));
    const nextMonth = () => setCurrentMonth(addMonths(currentMonth, 1));

    if (loading) return <p>Зареждане...</p>;
    if (error) return <p style={{ color: "red" }}>{error}</p>;

    return (
        <div className="management-page">
            <BackButton />
            <div className="header-bar">
                <img src={Logo} className="management-logo" alt="logo" />
                <h2>График на {specialistName || "специалист"}</h2>
                <button className="create-button" onClick={() => setShowCreateModal(true)}>
                    <FaPlus />
                </button>
            </div>

            <div className="navigation">
                <button className="navigation-button" onClick={prevMonth}><FaChevronLeft /></button>
                <h3>{format(currentMonth, "LLLL yyyy")}</h3>
                <button className="navigation-button" onClick={nextMonth}><FaChevronRight /></button>
            </div>

            <div className="calendar-grid">
                {["Пн","Вт","Ср","Чт","Пт","Сб","Нд"].map((d, idx) => (
                    <div key={idx} className="calendar-header">{d}</div>
                ))}

                {days.map((dayItem, idx) => {
                    const daySchedules = schedules
                        .filter(sch => isSameDay(parseISO(sch.date), dayItem))
                        .sort((a, b) => a.startTime.localeCompare(b.startTime));

                    return (
                        <div key={idx} className={`calendar-cell ${isSameMonth(dayItem, currentMonth) ? "" : "disabled"}`}>
                            <div className="day-number">{format(dayItem, "d")}</div>

                            {daySchedules.map((sch, i) => {
                                const isPast = isBefore(parseISO(sch.date), new Date());

                                return (
                                    <div key={i} className="schedule-card">
                                        <p><strong>Часове:</strong> {sch.startTime} - {sch.endTime}</p>
                                        {!isPast && (
                                            <div className="schedule-actions">
                                                <button onClick={() => handleEdit(sch)}><FaEdit /></button>
                                                <button onClick={() => handleDelete(sch.id)}><FaTrash /></button>
                                            </div>
                                        )}
                                    </div>
                                );
                            })}
                        </div>
                    )
                })}
            </div>

            {showUpdateModal && (
                <div className="popup-overlay">
                    <div className="popup-window">
                        <button className="popup-close" onClick={() => setShowUpdateModal(false)}>×</button>
                        <h3>Редакция на график</h3> <label> Начален час: <TimePicker className="popup-input"
                                                                                     onChange={setEditedStartTime}
                                                                                     value={editedStartTime}
                                                                                     disableClock={true} format="HH:mm"
                                                                                     minTime="05:00" maxTime="23:59"
                                                                                     clearIcon={null}/> </label>
                        <label> Краен час: <TimePicker className="popup-input" onChange={setEditedEndTime}
                                                       value={editedEndTime} disableClock={true} format="HH:mm"
                                                       minTime="05:00" maxTime="23:59" clearIcon={null}/> </label>
                        <div className="modal-actions">
                            <button onClick={handleSave}>Запази</button>
                        </div>
                    </div>
                </div>
            )}

            {showCreateModal && (
                <div className="popup-overlay">
                    <div className="popup-window">
                        <button className="popup-close" onClick={() => setShowCreateModal(false)}>×</button>
                        <h3>Създаване на график</h3> <label> От дата: <input type="date" value={startDate}
                                                                             onChange={(e) =>
                                                                                 setStartDate(e.target.value)}/>
                    </label> <label> До дата: <input type="date" value={endDate}
                                                     onChange={(e) => setEndDate(e.target.value)}/> </label>
                        <label> Начален час: <TimePicker className="popup-input" value={startTime}
                                                         onChange={setStartTime} disableClock={true} format="HH:mm"
                                                         minTime="05:00" maxTime="23:59" clearIcon={null}/> </label>
                        <label> Краен час: <TimePicker className="popup-input" value={endTime} onChange={setEndTime}
                                                       disableClock={true} format="HH:mm" minTime="05:00"
                                                       maxTime="23:59" clearIcon={null}/> </label>
                        <button onClick={handleGenerateSchedule}>Генерирай график</button>
                    </div>
                </div>
            )}
        </div>
    );
}

export default ScheduleManagement;
