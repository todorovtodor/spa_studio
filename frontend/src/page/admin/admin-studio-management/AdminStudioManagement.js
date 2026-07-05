import React, {useEffect, useState} from 'react';
import {FaPlus, FaEdit, FaTrash} from 'react-icons/fa';
import Logo from '../../../logo.svg';
import {Link} from "react-router-dom"
import BackButton from "../../../common/components/BackButton";

function AdminStudioManagement() {
    const [studios, setStudio] = useState([]);
    const [searchName, setSearchName] = useState("");
    const [searchAddress, setSearchAddress] = useState("");
    const [searchManager, setSearchManager] = useState("");

    useEffect(() => {
        fetch('/api/spa-studio/all')
            .then(response => {
                if (!response.ok) {
                    console.log(response);
                    throw new Error('Network response was not ok');
                }
                return response.json();
            })
            .then(data => {
                console.log(data);
                setStudio(data);
            })
            .catch(error => console.error('Грешка при зареждане на спа центрове:', error));
    }, []);


    const handleEdit = (studioId) => {
        window.location.href = `/studio-edit/${studioId}`;
    };

    const handleDelete = async (studioId) => {
        const confirmDelete = window.confirm("Сигурни ли сте, че искате да изтриете този спа център?");
        if (!confirmDelete) return;

        try {
            const response = await fetch(`/api/spa-studio/${studioId}`, {
                method: "DELETE",
            });

            const data = await response.json();

            if (response.ok) {
                alert(data.message);
                window.location.reload();
            } else {
                alert(data.message);
            }
        } catch (error) {
            console.error("Грешка при изтриване:", error);
            alert("Грешка при връзката със сървъра!");
        }
    };

    const filteredStudios = studios.filter(studio =>
        studio.name.toLowerCase().includes(searchName.toLowerCase()) &&
        studio.address.toLowerCase().includes(searchAddress.toLowerCase()) &&
        studio.manager.toLowerCase().includes(searchManager.toLowerCase())
    );

    return (
        <div className="management-page">
            <BackButton />
            <div className="header-bar">
                <img src={Logo} className="management-logo" alt="logo"/>
                <h2 className="page-title">Управление на спа центрове</h2>
                <Link to="/admin-studio-create">
                    <button className="create-button" aria-label="Създай нов спа център">
                        <FaPlus/>
                    </button>
                </Link>
            </div>

            <div className="search-bar">
                <input
                    type="text"
                    placeholder="Търси по име на спа център..."
                    value={searchName}
                    onChange={(e) => setSearchName(e.target.value)}
                />
                <input
                    type="text"
                    placeholder="Търси по адрес..."
                    value={searchAddress}
                    onChange={(e) => setSearchAddress(e.target.value)}
                />
                <input
                    type="text"
                    placeholder="Търси по име на управител..."
                    value={searchManager}
                    onChange={(e) => setSearchManager(e.target.value)}
                />
                <button
                    className="clear-filters-btn"
                    onClick={() => {
                        setSearchName("");
                        setSearchAddress("");
                        setSearchManager("");
                    }}
                >
                    Изчисти филтрите
                </button>
            </div>


            <table className="management-table">
                <thead>
                <tr>
                    <th>#</th>
                    <th>Име на спа център</th>
                    <th>Адрес</th>
                    <th>Управител</th>
                    <th>Редактиране</th>
                    <th>Изтриване</th>
                </tr>
                </thead>
                <tbody>
                {filteredStudios.map((studio, index) => (
                    <tr key={studio.id}>
                        <td>{index + 1}</td>
                        <td>{studio.name}</td>
                        <td>{studio.address}</td>
                        <td>{studio.manager}</td>
                        <td>
                            <button className="edit-studio-button" onClick={() => handleEdit(studio.id)}
                                    aria-label="Редактиране">
                                <FaEdit/>
                            </button>
                        </td>
                        <td>
                            <button className="delete-studio-button" onClick={() => handleDelete(studio.id)}
                                    aria-label="Изтриване">
                                <FaTrash/>
                            </button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
}

export default AdminStudioManagement;
