import React, { useState, useEffect, useContext } from 'react';
import {jwtDecode} from 'jwt-decode';
import AuthContext from '../../context/AuthContext';
import NameSection from '../../components/PersonalInformation/NameSection';
import AddressSection from '../../components/PersonalInformation/AddressSection';
import ContactInfoSection from '../../components/PersonalInformation/ContactInfoSection';
import EmploymentSection from '../../components/PersonalInformation/EmploymentSection';
import DocumentSection from '../../components/PersonalInformation/DocumentSection';

const PersonalInformationPage = () => {
    const { token } = useContext(AuthContext);
    const [employee, setEmployee] = useState(null);
    const [originalEmployee, setOriginalEmployee] = useState(null);

    const userId = token ? jwtDecode(token).uid : null;

    useEffect(() => {
        if (!token || !userId) return;
        const authHeader = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
        fetch(`http://localhost:9001/employees/byUserId/${userId}`, {
            headers: { Authorization: authHeader },
        })
            .then((res) => {
                if (!res.ok) throw new Error('Failed to fetch employee data');
                return res.json();
            })
            .then((data) => {
                setEmployee(data);
                setOriginalEmployee(data);
            })
            .catch((err) => console.error(err));
    }, [token, userId]);

    const handleSave = (updatedSection) => {
        const updatedEmployee = { ...employee, ...updatedSection };
        const authHeader = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
        fetch(`http://localhost:9001/employees/${employee.id}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                Authorization: authHeader,
            },
            body: JSON.stringify(updatedEmployee),
        })
            .then((res) => {
                if (!res.ok) throw new Error('Failed to update employee');
                return res.json();
            })
            .then((data) => {
                setEmployee(data);
                setOriginalEmployee(data);
                alert('Update saved successfully');
            })
            .catch((err) => {
                console.error(err);
                alert('Failed to save changes');
            });
    };

    const handleCancel = () => {
        if (window.confirm('Are you sure to discard all your changes?')) {
            setEmployee(originalEmployee);
        }
    };

    if (!token) return <div>Unauthorized</div>;
    if (!employee) return <div>Loading personal information...</div>;

    return (
        <div style={{ padding: '1rem' }}>
            <h2>Personal Information</h2>
            <NameSection employee={employee} onSave={handleSave} onCancel={handleCancel} />
            <AddressSection employee={employee} onSave={handleSave} onCancel={handleCancel} />
            <ContactInfoSection employee={employee} onSave={handleSave} onCancel={handleCancel} />
            <EmploymentSection employee={employee} onSave={handleSave} onCancel={handleCancel} />
            <DocumentSection employeeId={employee.id} token={token} />
        </div>
    );
};

export default PersonalInformationPage;