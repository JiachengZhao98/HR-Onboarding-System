import React, { useState } from 'react';

const EmployeeSearchBar = ({ onSearch, onReset }) => {
    const [keyword, setKeyword] = useState('');

    const handleSubmit = (e) => {
        e.preventDefault();
        if (!keyword) {
            onReset();
            return;
        }
        onSearch(keyword);
    };

    const handleReset = () => {
        setKeyword('');
        onReset();
    };

    return (
        <form onSubmit={handleSubmit} style={{ marginBottom: '1rem' }}>
            <input
                type="text"
                placeholder="Search by name..."
                value={keyword}
                onChange={(e) => setKeyword(e.target.value)}
            />
            <button type="submit">Search</button>
            <button type="button" onClick={handleReset}>Reset</button>
        </form>
    );
};

export default EmployeeSearchBar;