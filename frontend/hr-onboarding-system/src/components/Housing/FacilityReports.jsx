// components/Housing/FacilityReports.jsx
import React, { useEffect, useState } from 'react';
import { getFacilityReportsByHouseId } from '../../services/houseService';
import FacilityReport from './FacilityReport';

const FacilityReports = ({ house, employeeId, onRefresh }) => {
    const [reports, setReports] = useState([]);

    useEffect(() => {
        if (!house?.id) return;
        getFacilityReportsByHouseId(house.id)
            .then(setReports)
            .catch(err => console.error("Error fetching facility reports:", err));
    }, [house]);

    const refreshReports = async () => {
        const updated = await getFacilityReportsByHouseId(house.id);
        setReports(updated);
    };

    return (
        <div>
            <h2>Facility Reports</h2>
            {reports.map(report => (
                <FacilityReport
                    key={report.id}
                    report={report}
                    employeeId={employeeId}
                    onRefresh={refreshReports}
                />
            ))}
        </div>
    );
};

export default FacilityReports;