import React, { useState } from 'react';

const AddressSection = ({ employee, onSave, onCancel }) => {
    const [editMode, setEditMode] = useState(false);
    const primaryAddress = employee.addresses && employee.addresses[0] ? employee.addresses[0] : {};
    const secondaryAddress = employee.addresses && employee.addresses[1] ? employee.addresses[1] : {};

    const [localPrimary, setLocalPrimary] = useState({
        addressLine1: primaryAddress.addressLine1 || '',
        addressLine2: primaryAddress.addressLine2 || '',
        city: primaryAddress.city || '',
        state: primaryAddress.state || '',
        zipCode: primaryAddress.zipCode || '',
    });
    const [localSecondary, setLocalSecondary] = useState({
        addressLine1: secondaryAddress.addressLine1 || '',
        addressLine2: secondaryAddress.addressLine2 || '',
        city: secondaryAddress.city || '',
        state: secondaryAddress.state || '',
        zipCode: secondaryAddress.zipCode || '',
    });

    const handlePrimaryChange = (e) => {
        const { name, value } = e.target;
        setLocalPrimary({ ...localPrimary, [name]: value });
    };

    const handleSecondaryChange = (e) => {
        const { name, value } = e.target;
        setLocalSecondary({ ...localSecondary, [name]: value });
    };

    const handleEdit = () => setEditMode(true);

    const handleSave = () => {
        onSave({ addresses: [localPrimary, localSecondary] });
        setEditMode(false);
    };

    const handleCancel = () => {
        if (window.confirm('Are you sure to discard all your changes?')) {
            setLocalPrimary({
                addressLine1: primaryAddress.addressLine1 || '',
                addressLine2: primaryAddress.addressLine2 || '',
                city: primaryAddress.city || '',
                state: primaryAddress.state || '',
                zipCode: primaryAddress.zipCode || '',
            });
            setLocalSecondary({
                addressLine1: secondaryAddress.addressLine1 || '',
                addressLine2: secondaryAddress.addressLine2 || '',
                city: secondaryAddress.city || '',
                state: secondaryAddress.state || '',
                zipCode: secondaryAddress.zipCode || '',
            });
            setEditMode(false);
            onCancel();
        }
    };

    return (
        <section style={{ border: '1px solid #ccc', padding: '1rem', marginBottom: '1rem' }}>
            <h3>Address Section</h3>
            {editMode ? (
                <>
                    <h4>Primary Address</h4>
                    <div>
                        <label>Address Line 1:</label>
                        <input name="addressLine1" value={localPrimary.addressLine1} onChange={handlePrimaryChange} />
                    </div>
                    <div>
                        <label>Address Line 2:</label>
                        <input name="addressLine2" value={localPrimary.addressLine2} onChange={handlePrimaryChange} />
                    </div>
                    <div>
                        <label>City:</label>
                        <input name="city" value={localPrimary.city} onChange={handlePrimaryChange} />
                    </div>
                    <div>
                        <label>State:</label>
                        <input name="state" value={localPrimary.state} onChange={handlePrimaryChange} />
                    </div>
                    <div>
                        <label>Zip Code:</label>
                        <input name="zipCode" value={localPrimary.zipCode} onChange={handlePrimaryChange} />
                    </div>
                    <h4>Secondary Address</h4>
                    <div>
                        <label>Address Line 1:</label>
                        <input name="addressLine1" value={localSecondary.addressLine1} onChange={handleSecondaryChange} />
                    </div>
                    <div>
                        <label>Address Line 2:</label>
                        <input name="addressLine2" value={localSecondary.addressLine2} onChange={handleSecondaryChange} />
                    </div>
                    <div>
                        <label>City:</label>
                        <input name="city" value={localSecondary.city} onChange={handleSecondaryChange} />
                    </div>
                    <div>
                        <label>State:</label>
                        <input name="state" value={localSecondary.state} onChange={handleSecondaryChange} />
                    </div>
                    <div>
                        <label>Zip Code:</label>
                        <input name="zipCode" value={localSecondary.zipCode} onChange={handleSecondaryChange} />
                    </div>
                    <button onClick={handleSave}>Save</button>
                    <button onClick={handleCancel}>Cancel</button>
                </>
            ) : (
                <>
                    <h4>Primary Address</h4>
                    <p>{primaryAddress.addressLine1}</p>
                    <p>{primaryAddress.addressLine2}</p>
                    <p>
                        {primaryAddress.city}, {primaryAddress.state} {primaryAddress.zipCode}
                    </p>
                    <h4>Secondary Address</h4>
                    <p>{secondaryAddress.addressLine1}</p>
                    <p>{secondaryAddress.addressLine2}</p>
                    <p>
                        {secondaryAddress.city}, {secondaryAddress.state} {secondaryAddress.zipCode}
                    </p>
                    <button onClick={handleEdit}>Edit</button>
                </>
            )}
        </section>
    );
};

export default AddressSection;