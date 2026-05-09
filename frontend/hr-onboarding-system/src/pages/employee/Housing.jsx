import { useNavigate } from 'react-router-dom';
import { getEmployeeByUserId } from '../../services/employeeService';
import { useEffect, useState, useContext } from 'react';
import { jwtDecode } from 'jwt-decode';
import AuthContext from '../../context/AuthContext';
import { getHouseByHouseId, getEmployeesByHouseId, getFacilityReportsByHouseId } from '../../services/houseService';
import FacilityReports from '../../components/Housing/FacilityReports';
import NewFacilityReportForm from '../../components/Housing/NewFacilityReportForm';

const Housing = () => {
  const navigate = useNavigate();
  const { token } = useContext(AuthContext);
  const userId = jwtDecode(token).uid;

  const [employeeId, setEmployeeId] = useState("");
  const [houseId, setHouseId] = useState("");
  const [house, setHouse] = useState({});
  const [residents, setResidents] = useState([]);
  const [reports, setReports] = useState([]);

  useEffect(() => {
    const fetchEmployee = async () => {
      try {
        const employee = await getEmployeeByUserId(userId, token);
        setEmployeeId(employee.data.id);
        setHouseId(employee.data.houseId);
      } catch (error) {
        console.error("Error fetching employee:", error);
      }
    };
    fetchEmployee();
  }, [userId, token]);

  useEffect(() => {
    if (!houseId) return;
    getHouseByHouseId(houseId)
      .then(data => setHouse(data))
      .catch(error => console.error("Error fetching house:", error));
    console.log(house)
  }, [houseId]);

  useEffect(() => {
    if (!houseId) return;
    getEmployeesByHouseId(houseId)
      .then(data => setResidents(data))
      .catch(error => console.error("Error fetching residents:", error));
  }, [houseId]);

  const fetchReports = async () => {
    if (!houseId) return;
    try {
      const data = await getFacilityReportsByHouseId(houseId);
      setReports(data);
    } catch (err) {
      console.error("Error fetching facility reports:", err);
    }
  };

  return (
    <>
      <h2>Housing Info</h2>

      <div style={{ display: 'flex', justifyContent: 'space-around'}}>
        <div>
          <p><strong>Address:</strong> {house.address || 'Loading...'}</p>

          <h3>Residents</h3>
          {residents.length === 0 ? (
            <p>No residents found.</p>
          ) : (
            <table border="1" cellPadding="5" cellSpacing="0" style={{ width: "100%", marginBottom: "1rem" }}>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Cell Phone</th>
                </tr>
              </thead>
              <tbody>
                {residents.map((emp) => (
                  <tr key={emp.id}>
                    <td>{emp.preferredName || emp.firstName}</td>
                    <td>{emp.cellPhone}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>

        {/* New Report Form */}
        <NewFacilityReportForm
          house={house}
          employeeId={employeeId}
          onSuccess={fetchReports}
        />
      </div>

      <FacilityReports house={house} employeeId={employeeId} onRefresh={fetchReports} />
    </>
  );
};

export default Housing;
