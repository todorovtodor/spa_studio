import { Navigate } from 'react-router-dom';
import { jwtDecode } from 'jwt-decode';

// UX guard only: hides pages from the wrong role. The real authorization is enforced by the backend.
function RequireRole({ roles, children }) {
    try {
        const { role, exp } = jwtDecode(localStorage.getItem('jwtToken'));
        if (exp * 1000 > Date.now() && roles.includes(role)) {
            return children;
        }
    } catch (e) {
        // missing or malformed token
    }
    return <Navigate to="/login" replace />;
}

export default RequireRole;
