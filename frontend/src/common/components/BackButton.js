import React from "react";
import { useNavigate } from "react-router-dom";
import { FaArrowLeft } from "react-icons/fa";
import "./BackButton.css";

function BackButton({ fallbackTo = "/", label = "Назад" }) {
    const navigate = useNavigate();

    const handleBack = () => {
        if (window.history.length > 1) {
            navigate(-1);
            return;
        }

        navigate(fallbackTo);
    };

    return (
        <button type="button" className="back-button" onClick={handleBack} aria-label={label} title={label}>
            <FaArrowLeft aria-hidden="true" />
        </button>
    );
}

export default BackButton;