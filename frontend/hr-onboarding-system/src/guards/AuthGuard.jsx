import { useContext } from "react";
import { Outlet, Navigate, useLocation } from "react-router-dom";
import AuthContext from "../context/AuthContext";

const AuthGuard = ({ requiredRole }) => {
  const location = useLocation();
  const { token, role, applicationStatus, loading } = useContext(AuthContext);

  // If we're still validating the token, show spinner/placeholder
  if (loading) {
    return <div>Loading...</div>;
  }

  // If user is not logged in, redirect to login
  if (!token) {
    return <Navigate to="/login" />;
  }

  // If role mismatch, redirect
  if (requiredRole && role !== requiredRole) {
    return <Navigate to="/login" />;
  }

  if (requiredRole === "HR") {
    return <Outlet />;
  }

  // If user is EMPLOYEE => check applicationStatus
  if (requiredRole === "EMPLOYEE") {
    // "OPEN" or "REJECTED" => only /onboarding
    if (applicationStatus === "OPEN") {
      if (location.pathname !== "/onboarding") {
        alert("Please finish your Onboarding application");
        return <Navigate to="/onboarding" />;
      }
    }
    else if(applicationStatus === "REJECTED"){
      if (location.pathname !== "/onboarding") {
        alert("Please check your Onboarding application");
        return <Navigate to="/onboarding" />;
      }
    }
    // "PENDING" => only /pending
    else if (applicationStatus === "PENDING") {
      if (location.pathname !== "/pending") {
        alert("Your application is pending review");
        return <Navigate to="/pending" />;
      }
    }
    // "APPROVED" => normal pages but block /onboarding /pending
    else if (applicationStatus === "APPROVED") {
      if (location.pathname === "/onboarding" || location.pathname === "/pending") {
        alert("You have already been approved.");
        return <Navigate to="/home" />;
      }
    }
  }

  // All checks passed => allow child route
  return <Outlet />;
};

export default AuthGuard;
