// components/Housing/FacilityReport.jsx
import React, { useState, useEffect } from 'react';
import { addCommentToFacilityReport, getEmployeeByEmployeeId } from '../../services/houseService';
import FacilityReportDetail from './FacilityReportDetail';

const FacilityReport = ({ report, employeeId, onRefresh }) => {
    const [newComment, setNewComment] = useState('');
    const [creatorName, setCreatorName] = useState('');

    useEffect(() => {
        const fetchEmployeeName = async () => {
            try {
                const data = await getEmployeeByEmployeeId(report.employeeId);
                setCreatorName(`${data.firstName} ${data.lastName}`);
            } catch (error) {
                console.error("Error fetching report creator info:", error);
            }
        };

        if (report.employeeId) {
            fetchEmployeeName();
        }
    }, [report.employeeId]);

    const handleSubmit = async () => {
        if (!newComment.trim()) return;
        await addCommentToFacilityReport(report.id, employeeId, newComment);
        setNewComment('');
        onRefresh();
    };

    return (
        <div style={styles.container}>
            <h3>{report.title}</h3>
            <p><strong>Description:</strong> {report.description}</p>
            <p><strong>Created By:</strong> {creatorName}</p>
            <p><strong>Created At:</strong> {new Date(report.createDate).toLocaleString()}</p>
            <p><strong>Status:</strong> {report.status}</p>

            <h4>Details</h4>
            {report.facilityReportDetails.map(detail => (
                <FacilityReportDetail
                    key={detail.id}
                    detail={detail}
                    employeeId={employeeId}
                    onRefresh={onRefresh}
                />
            ))}

            <div style={{ marginTop: '1rem' }}>
                <input
                    type="text"
                    value={newComment}
                    onChange={(e) => setNewComment(e.target.value)}
                    placeholder="Add a comment..."
                    style={styles.input}
                />
                <button onClick={handleSubmit} style={styles.commentButton}>Comment</button>
            </div>
        </div>
    );
};

const styles = {
    container: {
        border: '1px solid #ccc',
        borderRadius: '8px',
        padding: '16px',
        marginBottom: '20px',
        backgroundColor: '#f9f9f9',
    },
    input: {
        padding: '8px',
        width: '70%',
        marginRight: '8px',
        borderRadius: '4px',
        border: '1px solid #ccc',
    },
    commentButton: {
        padding: '8px 12px',
        backgroundColor: '#28a745',
        color: 'white',
        border: 'none',
        borderRadius: '4px',
        cursor: 'pointer',
    }
};

export default FacilityReport;
