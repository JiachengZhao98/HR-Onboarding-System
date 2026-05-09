// context/AuthContext.jsx
import { createContext, useState, useEffect } from "react";
import { jwtDecode } from "jwt-decode";
import { validateToken } from "../services/authService";
import { getUserRole } from "../utils/auth";

const tokenFromStorage = localStorage.getItem("token");
const initialActive = tokenFromStorage ? !!jwtDecode(tokenFromStorage).active : false;
const initialStatus = localStorage.getItem("applicationStatus") || "";

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [token, setToken] = useState(tokenFromStorage);
  const [role, setRole] = useState(getUserRole());
  const [active, setActive] = useState(initialActive);
  const [applicationStatus, setApplicationStatus] = useState(initialStatus);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const checkToken = async () => {
      setLoading(true);
      if (!token) {
        setRole(null);
        setActive(false);
        setApplicationStatus(""); 
        setLoading(false);
        return;
      }
      try {
        await validateToken();
        const decoded = jwtDecode(token);
        const isActive = !!decoded.active;
        setActive(isActive);
        setRole(getUserRole());
      } catch (err) {
        logout();
      } finally {
        setLoading(false);
      }
    };

    checkToken();
  }, [token]);

  const saveApplicationStatus = (status) => {
    localStorage.setItem("applicationStatus", status);
    setApplicationStatus(status);
  };

  const login = (newToken) => {
    localStorage.setItem("token", newToken);
    setToken(newToken);
    setRole(getUserRole());
    // Optionally, set active immediately too:
    const decoded = jwtDecode(newToken);
    setActive(!!decoded.active);
  };

  const logout = () => {
    localStorage.removeItem("token");
    setToken(null);
    setRole(null);
    setActive(false);
    setLoading(false);
  };

  return (
    <AuthContext.Provider
      value={{
        token,
        role,
        active,
        applicationStatus, 
        setApplicationStatus: saveApplicationStatus, 
        loading,
        login,
        logout
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export default AuthContext;
