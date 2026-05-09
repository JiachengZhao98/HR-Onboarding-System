// components/Housing/FacilityReportDetail.jsx
import React, { useState, useEffect } from 'react';
import { updateComment, getEmployeeByEmployeeId } from '../../services/houseService';

const FacilityReportDetail = ({ detail, employeeId, onRefresh }) => {
    const [editing, setEditing] = useState(false);
    const [editedText, setEditedText] = useState(detail.comment);
    const [creatorName, setCreatorName] = useState('');

    useEffect(() => {
        const fetchEmployeeName = async () => {
            try {
                const data = await getEmployeeByEmployeeId(detail.employeeId);
                setCreatorName(`${data.firstName} ${data.lastName}`);
            } catch (error) {
                console.error("Error fetching detail creator info:", error);
            }
        };

        if (detail.employeeId) {
            fetchEmployeeName();
        }
    }, [detail.employeeId]);

    const handleSubmit = async () => {
        if (!editedText.trim()) return;
        await updateComment(detail.id, editedText);
        setEditing(false);
        onRefresh();
    };

    return (
        <div style={styles.detailBox}>
            {editing ? (
                <>
                    <input
                        value={editedText}
                        onChange={(e) => setEditedText(e.target.value)}
                        style={styles.input}
                    />
                    <button onClick={handleSubmit} style={styles.submitBtn}>Submit</button>
                </>
            ) : (
                <>
                    <p><strong>Comment:</strong> {detail.comment}</p>
                    <p><strong>By:</strong> {creatorName}</p>
                    <p><strong>Created:</strong> {new Date(detail.createDate).toLocaleString()}</p>
                    <p><strong>Modified:</strong> {new Date(detail.lastModificationDate).toLocaleString()}</p>
                    {detail.employeeId === employeeId && (
                        <button onClick={() => setEditing(true)} style={styles.editBtn}>Edit</button>
                    )}
                </>
            )}
        </div>
    );
};

const styles = {
    detailBox: {
        border: '1px dashed #aaa',
        padding: '10px',
        marginBottom: '10px',
        backgroundColor: '#fff',
        borderRadius: '6px',
    },
    input: {
        padding: '6px',
        width: '80%',
        marginBottom: '8px',
        borderRadius: '4px',
        border: '1px solid #ccc',
    },
    submitBtn: {
        padding: '6px 12px',
        backgroundColor: '#28a745',
        color: '#fff',
        border: 'none',
        borderRadius: '4px',
        cursor: 'pointer',
    },
    editBtn: {
        padding: '5px 10px',
        backgroundColor: '#007bff',
        color: 'white',
        border: 'none',
        borderRadius: '4px',
        cursor: 'pointer',
    },
};

export default FacilityReportDetail;
