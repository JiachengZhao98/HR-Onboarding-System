import { useState, useEffect } from "react";
import ApplicationTable from "../../components/ApplicationTable";
import { getAllApplications } from "../../services/applicationService";

const HrVisaStatusManagement = () => {
  const [applications, setApplications] = useState([]);

  useEffect(() => {
    getAllApplications()
      .then(data => setApplications(data))
      .catch(error => console.error("Error fetching applications:", error));
  }, []);

  const updateApplicationLocally = (updatedApp) => {
    setApplications(prevApps =>
      prevApps.map(app => app.id === updatedApp.id ? updatedApp : app)
    );
  };

  return (
    <ApplicationTable applications={applications} applicationType="OPT_STEM" updateApplicationLocally={updateApplicationLocally} />
  );
};

export default HrVisaStatusManagement;
