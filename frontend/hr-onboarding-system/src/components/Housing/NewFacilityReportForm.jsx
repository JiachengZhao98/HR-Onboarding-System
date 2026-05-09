import React, { useState } from 'react';
import { createReport } from '../../services/houseService';

const NewFacilityReportForm = ({ house, employeeId, onSuccess }) => {
    const [facilityId, setFacilityId] = useState('');
    const [title, setTitle] = useState('');
    const [description, setDescription] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!facilityId || !title.trim() || !description.trim()) return;

        try {
            await createReport(facilityId, employeeId, title, description);
            setFacilityId('');
            setTitle('');
            setDescription('');
            if (onSuccess) onSuccess();
        } catch (error) {
            console.error('Failed to create facility report:', error);
        }
    };

    return (
        <div style={styles.container}>
            <h3>Create New Facility Report</h3>
            <form onSubmit={handleSubmit}>
                <div style={styles.field}>
                    <label><strong>Facility</strong></label>
                    <select
                        value={facilityId}
                        onChange={(e) => setFacilityId(e.target.value)}
                        style={styles.select}
                    >
                        <option value="">Select a Facility</option>
                        {house.facilities?.map((facility) => (
                            <option key={facility.id} value={facility.id}>
                                {facility.type}
                            </option>
                        ))}
                    </select>
                </div>

                <div style={styles.field}>
                    <label><strong>Title</strong></label>
                    <input
                        type="text"
                        value={title}
                        onChange={(e) => setTitle(e.target.value)}
                        style={styles.input}
                    />
                </div>

                <div style={styles.field}>
                    <label><strong>Description</strong></label>
                    <textarea
                        value={description}
                        onChange={(e) => setDescription(e.target.value)}
                        rows="4"
                        style={styles.textarea}
                    />
                </div>

                <button type="submit" style={styles.button}>
                    Submit
                </button>
            </form>
        </div>
    );
};

const styles = {
    container: {
        border: '1px solid #ddd',
        borderRadius: '10px',
        padding: '24px',
        backgroundColor: '#f9f9f9',
        maxWidth: '450px',
        boxShadow: '0 4px 8px rgba(0,0,0,0.05)',
    },
    field: {
        marginBottom: '16px',
        display: 'flex',
        flexDirection: 'column',
    },
    label: {
        marginBottom: '6px',
        fontWeight: '600',
        fontSize: '14px',
        color: '#333',
    },
    select: {
        padding: '10px',
        borderRadius: '5px',
        border: '1px solid #ccc',
        fontSize: '14px',
    },
    input: {
        padding: '10px',
        borderRadius: '5px',
        border: '1px solid #ccc',
        fontSize: '14px',
    },
    textarea: {
        padding: '10px',
        borderRadius: '5px',
        border: '1px solid #ccc',
        fontSize: '14px',
        resize: 'vertical',
    },
    button: {
        padding: '10px 16px',
        backgroundColor: '#007bff',
        color: '#fff',
        border: 'none',
        borderRadius: '5px',
        fontWeight: '600',
        fontSize: '14px',
        cursor: 'pointer',
        transition: 'background-color 0.2s ease-in-out',
    },
};


export default NewFacilityReportForm;
