import { useContext } from "react";
import { NavLink, useNavigate } from "react-router-dom";
import AuthContext from "../context/AuthContext";
import "./Nav.css";

const Nav = () => {
  const { token, role, logout } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <nav className="navbar">
      <div className="nav-links">
        {/* Unauthenticated Users - Show "Log In" */}
        {!token && 
        <>
          <NavLink to="/login">Log In</NavLink>
        </>
        }

        {/* Employee Links */}
        {role === "EMPLOYEE" && (
          <>
            <NavLink to="/home">Home</NavLink>
            {/* <NavLink to="/documentation-page">Documents</NavLink> */}
            <NavLink to="/personal-information">Personal Info</NavLink>
            <NavLink to="/visa-status-management">Visa Status</NavLink>
            <NavLink to="/housing">Housing</NavLink>
          </>
        )}

        {/* HR Links */}
        {role === "HR" && (
          <>
            <NavLink to="/hr-home">Home</NavLink>
            <NavLink to="/employee-profiles">Employee Profiles</NavLink>
            <NavLink to="/hr-visa-status-management">Visa Status Management</NavLink>
            <NavLink to="/hire">Hire</NavLink>
            <NavLink to="/house-management">House Management</NavLink>
          </>
        )}
      </div>

      {/* User Status and Logout */}
      <div className="user-status">
        {token && (
          <>
            <span className="welcome-message">
              Welcome, {role === "HR" ? "HR Manager" : "Employee"}
            </span>
            <button className="logout-button" onClick={handleLogout}>
              Logout
            </button>
          </>
        )}
      </div>
    </nav>
  );
};

export default Nav;