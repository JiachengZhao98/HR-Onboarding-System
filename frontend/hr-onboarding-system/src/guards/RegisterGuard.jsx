import { Navigate, Outlet, useSearchParams } from 'react-router-dom';
import AuthContext from "../context/AuthContext";
import { useContext } from "react";

const RegisterGuard = () => {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token');
  const { logout } = useContext(AuthContext);

  // Redirect to login if no token is present
  if (!token) {
    logout();
    return <Navigate to="/login" state={{ error: 'Registration requires a valid token' }} />;
  }

  return <Outlet />; 
};

export default RegisterGuard;