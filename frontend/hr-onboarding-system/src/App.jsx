import { BrowserRouter, Routes, Route } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";

import Layout from "./components/Layout";
import Home from "./pages/employee/Home";
import PersonalInformation from "./pages/employee/PersonalInformation";
import VisaStatusManagement from "./pages/employee/VisaStatusManagement";
import Housing from "./pages/employee/Housing";
import HrHome from "./pages/hr/HrHome";
import Hire from "./pages/hr/Hire";
import EmployeeProfiles from "./pages/hr/EmployeeProfiles";
import HouseManagement from "./pages/hr/HouseManagement";
import HrVisaStatusManagement from "./pages/hr/HrVisaStatusManagement";
import AuthGuard from "./guards/AuthGuard";
import RegisterGuard from "./guards/RegisterGuard";
import Login from "./pages/Login";
import Register from "./pages/Register";
import DocumentationPage from "./pages/employee/DocumentationPage";
import Onboarding from "./pages/Onboarding";
import Pending from "./pages/Pending";

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<Layout />}>
            {/* Public Routes */}
            <Route index element={<Login />} />
            <Route path="/login" element={<Login />} />

            {/* Protected Register Route */}
            <Route element={<RegisterGuard />}>
              <Route path="/register" element={<Register />} />
            </Route>

            {/* Protected Routes for Employees */}
            <Route element={<AuthGuard requiredRole="EMPLOYEE" />}>
              <Route path="/home" element={<Home />} />
              <Route path="/documentation-page" element={<DocumentationPage />} />
              <Route path="/onboarding" element={<Onboarding />} />
              <Route path="/pending" element={<Pending />} />
              
              <Route
                path="/personal-information"
                element={<PersonalInformation />}
              />
              <Route
                path="/visa-status-management"
                element={<VisaStatusManagement />}
              />
              <Route path="/housing" element={<Housing />} />
            </Route>

            {/* Protected Routes for HR */}
            <Route element={<AuthGuard requiredRole="HR" />}>
              <Route path="/hr-home" element={<HrHome />} />
              <Route path="/employee-profiles" element={<EmployeeProfiles />} />
              <Route
                path="/hr-visa-status-management"
                element={<HrVisaStatusManagement />}
              />
              <Route path="/hire" element={<Hire />} />
              <Route path="/house-management" element={<HouseManagement />} />
            </Route>

            {/* Catch-All Route */}
            <Route path="*" element={<h1>Page Not Found</h1>} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
