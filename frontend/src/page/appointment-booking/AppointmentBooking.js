import React, {useCallback, useEffect, useState} from "react";
import {useNavigate} from "react-router-dom";
import {addWeeks, endOfWeek, format, parseISO, startOfWeek, subWeeks} from "date-fns";
import Logo from "../../logo.svg";
import "./AppointmentBooking.css"
import {UserRole} from "../../common/enum/UserRole";
import { bg } from 'date-fns/locale';
import BackButton from "../../common/components/BackButton";

function AppointmentBooking() {
    const navigate = useNavigate();
    const [allTreatments, setAllTreatments] = useState([]);
    const [allSpecialists, setAllSpecialists] = useState([]);
    const [treatments, setTreatments] = useState([]);
    const [specialists, setSpecialists] = useState([]);
    const [availableSlots, setAvailableSlots] = useState([]);
    const [spaStudios, setSpaStudios] = useState([]);

    const [selectedTreatment, setSelectedTreatment] = useState("");
    const [selectedSpecialist, setSelectedSpecialist] = useState("");
    const [selectedSpaStudio, setSelectedSpaStudio] = useState("");

    const [loading, setLoading] = useState(false);

    const spaStudioId = localStorage.getItem("spaStudioId");
    const userRole = localStorage.getItem("userRole");

    const [currentWeekStart, setCurrentWeekStart] = useState(startOfWeek(new Date(), {weekStartsOn: 1}));
    const currentWeekEnd = endOfWeek(currentWeekStart, {weekStartsOn: 1});

    const parseJsonSafe = async (response, fallback) => {
        if (!response.ok) {
            return fallback;
        }

        const text = await response.text();
        if (!text) {
            return fallback;
        }

        try {
            return JSON.parse(text);
        } catch {
            return fallback;
        }
    };

    const loadList = useCallback((url, setter) => {
        fetch(url)
            .then(res => parseJsonSafe(res, []))
            .then(data => setter(Array.isArray(data) ? data : []))
            .catch(() => setter([]));
    }, []);

    const filteredSlots = availableSlots.filter(slot => {
        const slotDate = parseISO(slot.start);
        return slotDate >= currentWeekStart && slotDate <= currentWeekEnd;
    });

    useEffect(() => {
        const studioId = userRole === UserRole.Customer ? selectedSpaStudio : spaStudioId;
        if (!studioId) {
            setAllTreatments([]);
            setAllSpecialists([]);
            setTreatments([]);
            setSpecialists([]);
            return;
        }

        const loadStudioData = async () => {
            try {
                const [treatmentsResponse, specialistsResponse] = await Promise.all([
                    fetch(`/api/treatment/all/studio/${studioId}`),
                    fetch(`/api/user/specialists/${studioId}`)
                ]);

                const treatmentsData = await parseJsonSafe(treatmentsResponse, []);
                const specialistsData = await parseJsonSafe(specialistsResponse, []);

                const safeTreatments = Array.isArray(treatmentsData) ? treatmentsData : [];
                const safeSpecialists = Array.isArray(specialistsData) ? specialistsData : [];

                setAllTreatments(safeTreatments);
                setAllSpecialists(safeSpecialists);
            } catch {
                setAllTreatments([]);
                setAllSpecialists([]);
            }
        };

        loadStudioData();
    }, [spaStudioId, selectedSpaStudio, userRole]);

    useEffect(() => {
        if (userRole === UserRole.Customer) {
            loadList("/api/spa-studio/all", setSpaStudios);
        }
    }, [loadList, userRole]);

    useEffect(() => {
        let nextTreatments = allTreatments;
        let nextSpecialists = allSpecialists;

        if (selectedSpecialist) {
            nextTreatments = allTreatments.filter(treatment =>
                Array.isArray(treatment.specialists) &&
                treatment.specialists.some(sp => String(sp.id) === String(selectedSpecialist))
            );
        }

        if (selectedTreatment) {
            const selectedTreatmentData = allTreatments.find(treatment =>
                String(treatment.id) === String(selectedTreatment)
            );
            const specialistIdsForTreatment = new Set(
                (selectedTreatmentData?.specialists || []).map(sp => String(sp.id))
            );

            nextSpecialists = allSpecialists.filter(sp =>
                specialistIdsForTreatment.has(String(sp.id))
            );
        }

        setTreatments(nextTreatments);
        setSpecialists(nextSpecialists);

        if (selectedTreatment && !nextTreatments.some(t => String(t.id) === String(selectedTreatment))) {
            setSelectedTreatment("");
        }

        if (selectedSpecialist && !nextSpecialists.some(sp => String(sp.id) === String(selectedSpecialist))) {
            setSelectedSpecialist("");
        }
    }, [allTreatments, allSpecialists, selectedTreatment, selectedSpecialist]);


    const handleSearch = async () => {
        if (!selectedTreatment || !selectedSpecialist) {
            alert("Моля, изберете услуга и специалист!");
            return;
        }
        setLoading(true);
        try {
            const params = new URLSearchParams({
                serviceId: selectedTreatment,
                specialistId: selectedSpecialist,
                startDate: format(currentWeekStart, "yyyy-MM-dd"),
                endDate: format(currentWeekEnd, "yyyy-MM-dd"),
            });

            const response = await fetch(`/api/appointment/available?${params.toString()}`);
            const data = await parseJsonSafe(response, []);
            setAvailableSlots(Array.isArray(data) ? data : []);
        } catch (err) {
            alert("Грешка при търсене на свободни часове: " + err.message);
        } finally {
            setLoading(false);
        }
    };

    const handleBook = async (slot) => {
        let customerEmail = null;

        if (userRole === UserRole.Customer) {
            const customerId = localStorage.getItem("customerId");
            if (!customerId) {
                alert("Няма валиден потребител.");
                return;
            }

            try {
                const res = await fetch(`/api/user/${customerId}`);
                if (!res.ok) throw new Error("Грешка при зареждане на потребителя");
                const userData = await parseJsonSafe(res, {});
                customerEmail = userData.email;
            } catch (err) {
                alert("Грешка при взимане на email: " + err.message);
                return;
            }
        } else {
            customerEmail = prompt("Въведете email на клиента:");
        }

        if (!customerEmail) return;

        try {
            const response = await fetch("/api/appointment/create", {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify({
                    startDateTime: slot.start,
                    endDateTime: slot.end,
                    customerEmail,
                    serviceId: selectedTreatment,
                    specialistId: slot.specialistId,
                }),
            });

            if (response.ok) {
                alert("Резервацията е направена успешно!");
                handleSearch();
            } else {
                const err = await response.json();
                alert(err.message || "Грешка при създаване на резервация");
            }
        } catch (err) {
            alert("Грешка: " + err.message);
        }
    };

    const handleGoToStudio = () => {
        localStorage.setItem('spaStudioId', spaStudioId);
        navigate(`/studio-edit/${spaStudioId}`);

    };

    const handleGoToSpecialists = () => {
        localStorage.setItem('spaStudioId', spaStudioId);
        navigate('/receptionist-specialist-management');
    }

    const handleGoToServices = () => {
        localStorage.setItem('spaStudioId', spaStudioId);
        navigate('/receptionist-service-management');
    }

    return (
        <div className="management-page">
            <BackButton />
            {userRole === UserRole.Receptionist && (
                <div className="top-buttons">
                    <button className="button" onClick={handleGoToStudio}>
                        Салон
                    </button>
                    <button className="button" onClick={handleGoToSpecialists}>
                        Специалисти
                    </button>
                    <button className="button" onClick={handleGoToServices}>
                        Услуги
                    </button>
                </div>
            )}

            <div className="header-bar">
                <img src={Logo} className="management-logo" alt="logo"/>
                <h2 className="management-page-title">Резервации</h2>
            </div>

            {userRole === UserRole.Customer && (
                <label>
                    Спа център:
                    <select
                        value={selectedSpaStudio}
                        onChange={e => setSelectedSpaStudio(e.target.value)}
                    >
                        <option value="">-- Изберете спа център --</option>
                        {spaStudios.map(ss => (
                            <option key={ss.id} value={ss.id}>
                                {ss.name}
                            </option>
                        ))}
                    </select>
                </label>
            )}

            <div className="filters">
                <label>
                    Лечение:
                    <select value={selectedTreatment} onChange={e => setSelectedTreatment(e.target.value)}>
                        <option value="">-- Всички --</option>
                        {treatments.map(t => (
                            <option key={t.id} value={t.id}>
                                {t.name} ({t.duration} мин.) - {t.price} лв.
                            </option>
                        ))}
                    </select>
                </label>

                <label>
                    Специалист:
                    <select value={selectedSpecialist} onChange={e => setSelectedSpecialist(e.target.value)}>
                        <option value="">-- Всички --</option>
                        {specialists.map(sp => (
                            <option key={sp.id} value={sp.id}>
                                {sp.name}
                            </option>
                        ))}
                    </select>
                </label>

                <button onClick={handleSearch}>Търси</button>

                <div className="week-actions">
                    <div className="navigation">
                        {format(currentWeekStart, "yyyy-MM-dd") !== format(startOfWeek(new Date(), {weekStartsOn: 1}),
                            "yyyy-MM-dd") && (
                            <button
                                className="navigation-button"
                                onClick={() => {
                                    setCurrentWeekStart(prev => {
                                        const newWeek = subWeeks(prev, 1);
                                        setTimeout(() => handleSearch(), 0);
                                        return newWeek;
                                    });
                                }}
                            >
                                ⬅
                            </button>
                        )}
                        <span>
                                {format(currentWeekStart, "dd.MM.yyyy")} - {format(currentWeekEnd, "dd.MM.yyyy")}
                            </span>
                        <button className="navigation-button"
                                onClick={() => {
                                    setCurrentWeekStart(prev => {
                                        const newWeek = addWeeks(prev, 1);
                                        setTimeout(() => handleSearch(), 0);
                                        return newWeek;
                                    });
                                }}>➡
                        </button>
                    </div>
                </div>
            </div>

            <div className="results">
                {loading && <p>Зареждане...</p>}
                {!loading && filteredSlots.length === 0 && <p>Няма свободни часове</p>}

                {!loading && (
                    <div className="week-grid">
                        {Array.from({length: 7}).map((_, i) => {
                            const day = addWeeks(currentWeekStart, 0); // взимаме текущата седмица
                            const currentDay = new Date(day);
                            currentDay.setDate(currentWeekStart.getDate() + i);

                            const daySlots = filteredSlots.filter(slot =>
                                format(parseISO(slot.start), "yyyy-MM-dd") === format(currentDay, "yyyy-MM-dd")
                            );

                            return (
                                <div key={i} className="day-block">
                                    <h4>{format(currentDay, "EEEE dd.MM", {locale: bg} )}</h4>
                                    <div className="slots-container">
                                        {daySlots.length === 0 ? (
                                            <p className="no-slots">Няма часове</p>
                                        ) : (
                                            daySlots.map((slot, idx) => (
                                                <button
                                                    key={idx}
                                                    className="slot-btn"
                                                    onClick={() => handleBook(slot)}
                                                >
                                                    {format(parseISO(slot.start), "HH:mm")}
                                                </button>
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
    )
        ;
}

export default AppointmentBooking;
