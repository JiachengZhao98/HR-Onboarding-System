import React, { useState } from 'react';

const EmploymentSection = ({ employee, onSave, onCancel }) => {
    const activeVisa = (employee.visaStatus || []).find(v => v.activeFlag) || {};
    const emergencyContacts = (employee.contacts || []).filter(c => c.type === 'Emergency');
    const [editMode, setEditMode] = useState(false);
    const [localData, setLocalData] = useState({
        visaType: activeVisa.visaType || '',
        visaStartDate: activeVisa.startDate ? activeVisa.startDate.slice(0, 10) : '',
        visaEndDate: activeVisa.endDate ? activeVisa.endDate.slice(0, 10) : '',
        title: employee.title || '',
        emergencyContacts: emergencyContacts.map(c => ({
            id: c.id || '',
            firstName: c.firstName || '',
            lastName: c.lastName || '',
            phone: c.phone || '',
            relationship: c.relationship || '',
            address: c.address || '',
            type: 'Emergency',
        })),
    });

    const handleChange = (e) => {
        const { name, value } = e.target;
        setLocalData(prev => ({ ...prev, [name]: value }));
    };

    const handleEmergencyContactChange = (index, field, value) => {
        setLocalData(prev => {
            const updatedContacts = [...prev.emergencyContacts];
            updatedContacts[index] = { ...updatedContacts[index], [field]: value };
            return { ...prev, emergencyContacts: updatedContacts };
        });
    };

    const handleAddEmergencyContact = () => {
        setLocalData(prev => ({
            ...prev,
            emergencyContacts: [
                ...prev.emergencyContacts,
                {
                    id: '',
                    firstName: '',
                    lastName: '',
                    phone: '',
                    relationship: '',
                    address: '',
                    type: 'Emergency',
                }
            ]
        }));
    };

    const handleEdit = () => {
        setEditMode(true);
    };

    const handleSave = () => {
        // 更新 visaStatus 数组：找到 activeFlag=true 的对象进行覆盖；若没有则插入
        const updatedVisaStatus = (employee.visaStatus || []).map(v => {
            if (v.activeFlag) {
                return {
                    ...v,
                    visaType: localData.visaType,
                    startDate: localData.visaStartDate,
                    endDate: localData.visaEndDate
                };
            }
            return v;
        });

        if (!(employee.visaStatus || []).some(v => v.activeFlag)) {
            updatedVisaStatus.push({
                id: '',
                visaType: localData.visaType,
                startDate: localData.visaStartDate,
                endDate: localData.visaEndDate,
                activeFlag: true,
            });
        }

        const nonEmergencyContacts = (employee.contacts || []).filter(c => c.type !== 'Emergency');
        const updatedContacts = [...nonEmergencyContacts, ...localData.emergencyContacts];

        const updatedEmployee = {
            ...employee,
            title: localData.title,
            visaStatus: updatedVisaStatus,
            contacts: updatedContacts,
        };

        onSave(updatedEmployee);
        setEditMode(false);
    };

    const handleCancelEdit = () => {
        if (window.confirm('Are you sure to discard all your changes?')) {
            const resetActiveVisa = (employee.visaStatus || []).find(v => v.activeFlag) || {};
            const resetEmergencyContacts = (employee.contacts || []).filter(c => c.type === 'Emergency');
            setLocalData({
                visaType: resetActiveVisa.visaType || '',
                visaStartDate: resetActiveVisa.startDate ? resetActiveVisa.startDate.slice(0, 10) : '',
                visaEndDate: resetActiveVisa.endDate ? resetActiveVisa.endDate.slice(0, 10) : '',
                title: employee.title || '',
                emergencyContacts: resetEmergencyContacts.map(c => ({
                    id: c.id || '',
                    firstName: c.firstName || '',
                    lastName: c.lastName || '',
                    phone: c.phone || '',
                    relationship: c.relationship || '',
                    address: c.address || '',
                    type: 'Emergency',
                })),
            });
            setEditMode(false);
            onCancel();
        }
    };

    const displayVisa = (employee.visaStatus || []).find(v => v.activeFlag) || {};
    const displayEmergencyContacts = (employee.contacts || []).filter(c => c.type === 'Emergency');

    return (
        <section style={{ border: '1px solid #ccc', padding: '1rem', marginBottom: '1rem' }}>
            <h3>Employment Section</h3>

            {editMode ? (
                <>
                    {/* Work Authorization */}
                    <div>
                        <label>Work Authorization (Visa Type): </label>
                        <input
                            name="visaType"
                            value={localData.visaType}
                            onChange={handleChange}
                        />
                    </div>

                    <div>
                        <label>Work Authorization Start Date: </label>
                        <input
                            type="date"
                            name="visaStartDate"
                            value={localData.visaStartDate}
                            onChange={handleChange}
                        />
                    </div>

                    <div>
                        <label>Work Authorization End Date: </label>
                        <input
                            type="date"
                            name="visaEndDate"
                            value={localData.visaEndDate}
                            onChange={handleChange}
                        />
                    </div>

                    {/* Title */}
                    <div>
                        <label>Title: </label>
                        <input
                            name="title"
                            value={localData.title}
                            onChange={handleChange}
                        />
                    </div>

                    {/* Emergency Contacts */}
                    <h4>Emergency Contacts</h4>
                    {localData.emergencyContacts.map((contact, index) => (
                        <div
                            key={index}
                            style={{ border: '1px dashed #aaa', marginBottom: '0.5rem', padding: '0.5rem' }}
                        >
                            <div>
                                <label>First Name: </label>
                                <input
                                    value={contact.firstName}
                                    onChange={(e) => handleEmergencyContactChange(index, 'firstName', e.target.value)}
                                />
                            </div>
                            <div>
                                <label>Last Name: </label>
                                <input
                                    value={contact.lastName}
                                    onChange={(e) => handleEmergencyContactChange(index, 'lastName', e.target.value)}
                                />
                            </div>
                            <div>
                                <label>Phone: </label>
                                <input
                                    value={contact.phone}
                                    onChange={(e) => handleEmergencyContactChange(index, 'phone', e.target.value)}
                                />
                            </div>
                            <div>
                                <label>Address: </label>
                                <input
                                    value={contact.address}
                                    onChange={(e) => handleEmergencyContactChange(index, 'address', e.target.value)}
                                />
                            </div>
                            <div>
                                <label>Relationship: </label>
                                <input
                                    value={contact.relationship}
                                    onChange={(e) => handleEmergencyContactChange(index, 'relationship', e.target.value)}
                                />
                            </div>
                        </div>
                    ))}

                    <button onClick={handleAddEmergencyContact}>Add Emergency Contact</button>
                    <br />
                    <button onClick={handleSave}>Save</button>
                    <button onClick={handleCancelEdit}>Cancel</button>
                </>
            ) : (
                <>
                    <p>
                        <strong>Work Authorization:</strong> {displayVisa.visaType || ''}
                    </p>
                    <p>
                        <strong>Work Authorization Start Date:</strong>{' '}
                        {displayVisa.startDate ? displayVisa.startDate.slice(0, 10) : ''}
                    </p>
                    <p>
                        <strong>Work Authorization End Date:</strong>{' '}
                        {displayVisa.endDate ? displayVisa.endDate.slice(0, 10) : ''}
                    </p>
                    <p>
                        <strong>Title:</strong> {employee.title || ''}
                    </p>

                    <h4>Emergency Contacts</h4>
                    {displayEmergencyContacts.length > 0 ? (
                        displayEmergencyContacts.map((contact, index) => (
                            <div key={index} style={{ marginBottom: '0.5rem' }}>
                                <p><strong>Name:</strong> {contact.firstName} {contact.lastName}</p>
                                <p><strong>Phone:</strong> {contact.phone}</p>
                                {contact.address && <p><strong>Address:</strong> {contact.address}</p>}
                                <p><strong>Relationship:</strong> {contact.relationship}</p>
                            </div>
                        ))
                    ) : (
                        <p>No emergency contacts available.</p>
                    )}

                    <button onClick={handleEdit}>Edit</button>
                </>
            )}
        </section>
    );
};

export default EmploymentSection;