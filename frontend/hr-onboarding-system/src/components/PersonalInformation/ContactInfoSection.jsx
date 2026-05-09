import React, { useState } from 'react';

const ContactInfoSection = ({ employee, onSave, onCancel }) => {
    const [editMode, setEditMode] = useState(false);
    const [localData, setLocalData] = useState({
        email: employee.email || '',
        workEmail: employee.workEmail || '',
        cellPhone: employee.cellPhone || '',
        workPhone: employee.workPhone || '',
    });

    const handleChange = (e) => {
        const { name, value } = e.target;
        setLocalData({ ...localData, [name]: value });
    };

    const handleEdit = () => setEditMode(true);

    const handleSave = () => {
        onSave({ ...localData });
        setEditMode(false);
    };

    const handleCancel = () => {
        if (window.confirm('Are you sure to discard all your changes?')) {
            setLocalData({
                email: employee.email || '',
                workEmail: employee.workEmail || '',
                cellPhone: employee.cellPhone || '',
                workPhone: employee.workPhone || '',
            });
            setEditMode(false);
            onCancel();
        }
    };

    return (
        <section style={{ border: '1px solid #ccc', padding: '1rem', marginBottom: '1rem' }}>
            <h3>Contact Info Section</h3>
            {editMode ? (
                <>
                    <div>
                        <label>Personal Email:</label>
                        <input name="email" value={localData.email} onChange={handleChange} />
                    </div>
                    <div>
                        <label>Work Email:</label>
                        <input name="workEmail" value={localData.workEmail} onChange={handleChange} />
                    </div>
                    <div>
                        <label>Cell Phone:</label>
                        <input name="cellPhone" value={localData.cellPhone} onChange={handleChange} />
                    </div>
                    <div>
                        <label>Work Phone:</label>
                        <input name="workPhone" value={localData.workPhone} onChange={handleChange} />
                    </div>
                    <button onClick={handleSave}>Save</button>
                    <button onClick={handleCancel}>Cancel</button>
                </>
            ) : (
                <>
                    <p>
                        <strong>Personal Email:</strong> {employee.email}
                    </p>
                    <p>
                        <strong>Work Email:</strong> {employee.workEmail}
                    </p>
                    <p>
                        <strong>Cell Phone:</strong> {employee.cellPhone}
                    </p>
                    <p>
                        <strong>Work Phone:</strong> {employee.workPhone}
                    </p>
                    <button onClick={handleEdit}>Edit</button>
                </>
            )}
        </section>
    );
};

export default ContactInfoSection;