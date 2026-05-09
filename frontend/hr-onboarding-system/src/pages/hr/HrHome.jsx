import { useState, useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import ApplicationTable from "../../components/ApplicationTable";
import { getAllApplications } from "../../services/applicationService";


const HrHome = () => {
  // // Get the location state when navigating to this page from another page
  const location = useLocation();

  const [applications, setApplications] = useState([]);

  useEffect(() => {
    const fetchApplicationsWithNames = async () => {
      try {
        const apps = await getAllApplications();

        const filteredApps = apps.filter(
          (app) => app.status !== 'REJECTED' && app.status !== 'COMPLETED'
        );

        const enrichedApps = await Promise.all(
          filteredApps.map(async (app) => {
            try {
              const employee = await getEmployeeByEmployeeId(app.employeeId);
              return {
                ...app,
                employeeName: employee.preferredName || `${employee.firstName} ${employee.lastName}`
              };
            } catch (err) {
              console.error(`Error fetching employee ${app.employeeId}:`, err);
              return { ...app, employeeName: 'Unknown' };
            }
          })
        );

        setApplications(enrichedApps);
      } catch (error) {
        console.error("Error fetching applications:", error);
      }
    };

    fetchApplicationsWithNames();
  }, []);

  return (
    <>
      <h1>HR Home</h1>

      <table border="1" cellPadding="8" style={{ width: '100%', marginTop: '1rem' }}>
        <thead>
          <tr>
            <th>ID</th>
            <th>Legal Name</th>
            <th>Type</th>
            <th>Status</th>
            <th>Last Modification Date</th>
          </tr>
        </thead>
        <tbody>
          {applications.map((app) => (
            <tr key={app.id}>
              <td>{app.id}</td>
              <td>{app.employeeName}</td>
              <td>{app.applicationType}</td>
              <td>{app.status}</td>
              <td>{new Date(app.lastModificationDate).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </table>




    </>
  );
};

export default HrHome;
