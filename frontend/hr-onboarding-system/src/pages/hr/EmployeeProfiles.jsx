import React, { useContext, useEffect, useState } from "react";
import AuthContext from "../../context/AuthContext";
import EmployeeDetailView from "../../components/employeeprofiles/EmployeeDetailView";

const EmployeeProfiles = () => {
    const { token, role } = useContext(AuthContext);
    const [employees, setEmployees] = useState([]);
    const [selectedEmployee, setSelectedEmployee] = useState(null);
    const [searchKeyword, setSearchKeyword] = useState("");
    const [loading, setLoading] = useState(false);
    const [page, setPage] = useState(0);
    const [pageSize, setPageSize] = useState(10);
    const [totalPages, setTotalPages] = useState(1);
    const [isSearchMode, setIsSearchMode] = useState(false);
    const authHeader = token.startsWith("Bearer ") ? token : `Bearer ${token}`;

    useEffect(() => {
        if (role === "HR" && token) {
            fetchPaginatedEmployees(0, pageSize);
        }
    }, [role, token]);

    const fetchPaginatedEmployees = (pageNum, size) => {
        setLoading(true);
        const url = `http://localhost:9001/employees/hr/paginated?page=${pageNum}&size=${size}`;
        fetch(url, {
            method: "GET",
            headers: { Authorization: authHeader },
        })
            .then((res) => {
                if (!res.ok) throw new Error("Failed to fetch paginated employees");
                return res.json();
            })
            .then((pageData) => {
                setEmployees(pageData.content);
                setSelectedEmployee(null);
                setLoading(false);
                setPage(pageData.number);
                setPageSize(pageData.size);
                setTotalPages(pageData.totalPages);
                setIsSearchMode(false);
            })
            .catch((err) => {
                console.error(err);
                setLoading(false);
            });
    };

    const handleSearch = (e) => {
        e.preventDefault();
        if (!searchKeyword) {
            fetchPaginatedEmployees(0, pageSize);
            return;
        }
        setLoading(true);
        const url = `http://localhost:9001/employees/hr/search?keyword=${encodeURIComponent(searchKeyword)}`;
        fetch(url, {
            method: "GET",
            headers: { Authorization: authHeader },
        })
            .then((res) => {
                if (!res.ok) throw new Error("Failed to search employees");
                return res.json();
            })
            .then((data) => {
                setEmployees(data);
                setSelectedEmployee(null);
                setLoading(false);
                setIsSearchMode(true);
            })
            .catch((err) => {
                console.error(err);
                setLoading(false);
            });
    };

    const handleResetSearch = () => {
        setSearchKeyword("");
        fetchPaginatedEmployees(0, pageSize);
    };

    const handleViewDetail = (empId) => {
        setLoading(true);
        fetch(`http://localhost:9001/employees/hr/${empId}`, {
            method: "GET",
            headers: { Authorization: authHeader },
        })
            .then((res) => {
                if (!res.ok) throw new Error("Failed to fetch employee details");
                return res.json();
            })
            .then((emp) => {
                setSelectedEmployee(emp);
                setLoading(false);
            })
            .catch((err) => {
                console.error(err);
                setLoading(false);
            });
    };

    const handlePageChange = (newPage) => {
        if (!isSearchMode && newPage >= 0 && newPage < totalPages) {
            fetchPaginatedEmployees(newPage, pageSize);
        }
    };

    const handleGoFirst = () => {
        if (!isSearchMode) fetchPaginatedEmployees(0, pageSize);
    };
    const handleGoLast = () => {
        if (!isSearchMode) fetchPaginatedEmployees(totalPages - 1, pageSize);
    };
    const handleGoPrev = () => {
        if (!isSearchMode && page > 0) fetchPaginatedEmployees(page - 1, pageSize);
    };
    const handleGoNext = () => {
        if (!isSearchMode && page < totalPages - 1) fetchPaginatedEmployees(page + 1, pageSize);
    };

    const pageNumbers = [];
    for (let i = 1; i <= totalPages; i++) {
        pageNumbers.push(i);
    }
    const handleGoPage = (p) => {
        if (!isSearchMode) fetchPaginatedEmployees(p - 1, pageSize);
    };

    const handleEmployeeUpdate = (updatedEmployee) => {
        setSelectedEmployee(updatedEmployee); // Update full employee object

        // Update the employee list without losing existing details
        setEmployees((prevEmployees) =>
            prevEmployees.map((emp) =>
                emp.id === updatedEmployee.id ? updatedEmployee : emp
            )
        );
    };

    if (role !== "HR" || !token) {
        return <div>Unauthorized</div>;
    }

    return (
        <div style={{ padding: "1rem" }}>
            <h2>Employee Profiles</h2>
            <form onSubmit={handleSearch} style={{ marginBottom: "1rem" }}>
                <input
                    type="text"
                    placeholder="Search by name..."
                    value={searchKeyword}
                    onChange={(e) => setSearchKeyword(e.target.value)}
                />
                <button type="submit">Search</button>
                <button type="button" onClick={handleResetSearch}>
                    Reset
                </button>
            </form>
            {loading && <p>Loading...</p>}
            {!loading && (
                <>
                    {!isSearchMode && (
                        <div style={{ marginBottom: "0.5rem" }}>
                            <button onClick={handleGoFirst} disabled={page === 0}>First Page</button>
                            <button onClick={handleGoPrev} disabled={page === 0}>Previous Page</button>
                            {pageNumbers.map((num) => (
                                <button
                                    key={num}
                                    onClick={() => handleGoPage(num)}
                                    style={{ fontWeight: num === page + 1 ? "bold" : "normal" }}
                                >
                                    {num}
                                </button>
                            ))}
                            <button onClick={handleGoNext} disabled={page >= totalPages - 1}>Next Page</button>
                            <button onClick={handleGoLast} disabled={page >= totalPages - 1}>Last Page</button>
                        </div>
                    )}
                    <table border="1" cellPadding="5" cellSpacing="0" style={{ width: "100%", marginBottom: "1rem" }}>
                        <thead>
                        <tr>
                            <th>Name</th>
                            <th>SSN (last 4)</th>
                            <th>Start Date</th>
                            <th>Visa Status</th>
                            <th>Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        {employees.map((emp) => {
                            const last4 = emp.ssn
                                ? emp.ssn.slice(-4).padStart(emp.ssn.length, "*")
                                : "";
                            let visa = "";
                            if (Array.isArray(emp.visaStatus)) {
                                const activeVisa = emp.visaStatus.find((v) => v.activeFlag);
                                visa = activeVisa ? activeVisa.visaType : "";
                            }
                            return (
                                <tr key={emp.id}>
                                    <td>{emp.firstName} {emp.lastName}</td>
                                    <td>{last4}</td>
                                    <td>{emp.startDate ? emp.startDate.slice(0, 10) : ""}</td>
                                    <td>{visa}</td>
                                    <td>
                                        <button onClick={() => handleViewDetail(emp.id)}>View</button>
                                    </td>
                                </tr>
                            );
                        })}
                        </tbody>
                    </table>
                </>
            )}
            {selectedEmployee && (
                <EmployeeDetailView employee={selectedEmployee} onEmployeeUpdate={handleEmployeeUpdate} />
            )}
        </div>
    );
};

export default EmployeeProfiles;