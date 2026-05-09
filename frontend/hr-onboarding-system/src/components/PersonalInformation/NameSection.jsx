import React, { useState, useRef, useEffect } from 'react';

const NameSection = ({ employee: initialEmployee, onSave, onCancel }) => {
    const [employee, setEmployee] = useState(initialEmployee);
    const [editMode, setEditMode] = useState(false);
    const fileInputRef = useRef(null);

    useEffect(() => {
        setEmployee(initialEmployee);
    }, [initialEmployee]);

    const calculateAge = (dob) => {
        if (!dob) return '';
        const birthDate = new Date(dob);
        const diff = Date.now() - birthDate.getTime();
        return new Date(diff).getUTCFullYear() - 1970;
    };

    const handleEdit = () => {
        setEditMode(true);
    };

    const handleSave = () => {
        onSave(employee);
        setEditMode(false);
    };

    const handleCancel = () => {
        if (window.confirm('Are you sure to discard all your changes?')) {
            setEmployee(initialEmployee);
            setEditMode(false);
            onCancel();
        }
    };

    const handleChangeAvatarClick = () => {
        if (fileInputRef.current) {
            fileInputRef.current.click();
        }
    };

    const handleAvatarFileChange = async (e) => {
        const file = e.target.files?.[0];
        if (!file) return;
        try {
            const rawToken = localStorage.getItem('token') || '';
            const finalToken = rawToken.startsWith('Bearer ') ? rawToken : `Bearer ${rawToken}`;

            const formData = new FormData();
            formData.append('file', file);

            const res = await fetch(`http://localhost:9001/employees/${employee.id}/avatar`, {
                method: 'PUT',
                headers: { Authorization: finalToken },
                body: formData
            });
            if (!res.ok) {
                throw new Error('Failed to upload avatar');
            }
            const updatedEmp = await res.json();
            // updatedEmp.avatar is presumably a presigned or public URL
            setEmployee((prev) => ({ ...prev, avatar: updatedEmp.avatar }));
            setEditMode(true);
        } catch (err) {
            console.error(err);
            alert('Failed to upload avatar');
        }
    };

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setEmployee((prev) => ({ ...prev, [name]: value }));
    };

    return (
        <section style={{ border: '1px solid #ccc', padding: '1rem', marginBottom: '1rem' }}>
            <h3>Name Section</h3>
            {editMode ? (
                <>
                    <div>
                        <label>First Name: </label>
                        <input name="firstName" value={employee.firstName || ''} onChange={handleInputChange} />
                    </div>
                    <div>
                        <label>Last Name: </label>
                        <input name="lastName" value={employee.lastName || ''} onChange={handleInputChange} />
                    </div>
                    <div>
                        <label>Preferred Name: </label>
                        <input name="preferredName" value={employee.preferredName || ''} onChange={handleInputChange} />
                    </div>
                    <div>
                        <strong>Avatar:</strong>{' '}
                        {employee.avatar ? (
                            <img
                                src={employee.avatar}
                                alt="Avatar"
                                width="100"
                                style={{ verticalAlign: 'middle' }}
                                onLoad={() => console.log('Avatar loaded:', employee.avatar)}
                                onError={() => console.log('Failed to load:', employee.avatar)}
                            />
                        ) : (
                            'No avatar'
                        )}
                        <input
                            type="file"
                            ref={fileInputRef}
                            style={{ display: 'none' }}
                            accept="image/*"
                            onChange={handleAvatarFileChange}
                        />
                        <button onClick={handleChangeAvatarClick} style={{ marginLeft: '1rem' }}>
                            Change Avatar
                        </button>
                    </div>
                    <div>
                        <label>Date of Birth: </label>
                        <input
                            type="date"
                            name="dob"
                            value={employee.dob ? employee.dob.slice(0, 10) : ''}
                            onChange={handleInputChange}
                        />
                    </div>
                    <div>
                        <label>Gender: </label>
                        <select name="gender" value={employee.gender || ''} onChange={handleInputChange}>
                            <option value="">Select</option>
                            <option value="Male">Male</option>
                            <option value="Female">Female</option>
                            <option value="Other">Other</option>
                            <option value="PreferNotToSay">Prefer Not To Say</option>
                        </select>
                    </div>
                    <div>
                        <label>SSN (Full): </label>
                        <input name="ssn" value={employee.ssn || ''} onChange={handleInputChange} />
                    </div>
                    <button onClick={handleSave}>Save</button>
                    <button onClick={handleCancel} style={{ marginLeft: '0.5rem' }}>
                        Cancel
                    </button>
                </>
            ) : (
                <>
                    <p>
                        <strong>Full Name:</strong> {employee.firstName} {employee.lastName}
                    </p>
                    <p>
                        <strong>Preferred Name:</strong> {employee.preferredName}
                    </p>
                    <div>
                        <strong>Avatar:</strong>{' '}
                        {employee.avatar ? (
                            <img
                                src={employee.avatar}
                                alt="Avatar"
                                width="100"
                                style={{ verticalAlign: 'middle' }}
                                onLoad={() => console.log('Avatar loaded:', employee.avatar)}
                                onError={() => console.log('Failed to load:', employee.avatar)}
                            />
                        ) : (
                            'No avatar'
                        )}
                    </div>
                    <p>
                        <strong>Date of Birth:</strong>{' '}
                        {employee.dob ? employee.dob.slice(0, 10) : ''}
                    </p>
                    <p>
                        <strong>Age:</strong> {employee.dob ? calculateAge(employee.dob) : ''}
                    </p>
                    <p>
                        <strong>Gender:</strong> {employee.gender}
                    </p>
                    <p>
                        <strong>SSN (last 4 digits):</strong>{' '}
                        {employee.ssn
                            ? employee.ssn.slice(-4).padStart(employee.ssn.length, '*')
                            : ''}
                    </p>
                    <button onClick={handleEdit}>Edit</button>
                </>
            )}
        </section>
    );
};

export default NameSection;