import axios from "axios";

const API_BASE_URL = "http://localhost:9001/employees";

// Helper: returns the Authorization header object (ensures the token has "Bearer " prefix)
const getAuthHeader = (token) => {
    return {
        Authorization: token.startsWith("Bearer ") ? token : `Bearer ${token}`,
    };
};

// Employee (for EMPLOYEE role) API calls

// Retrieve employee by userId (from Auth Service)
export const getEmployeeByUserId = (userId, token) => {
    return axios.get(`${API_BASE_URL}/byUserId/${userId}`, {
        headers: getAuthHeader(token),
    });
};

// Create a new employee profile
export const createEmployee = (employeeData, token) => {
    return axios.post(API_BASE_URL, employeeData, {
        headers: { ...getAuthHeader(token), "Content-Type": "application/json" },
    });
};

// Update employee profile (PUT)
export const updateEmployee = (employeeId, data, token) => {
    return axios.put(`${API_BASE_URL}/${employeeId}`, data, {
        headers: { ...getAuthHeader(token), "Content-Type": "application/json" },
    });
};

// Retrieve employee's uploaded documents
export const getEmployeeDocuments = (employeeId, token) => {
    return axios.get(`${API_BASE_URL}/${employeeId}/documents`, {
        headers: getAuthHeader(token),
    });
};

// Upload a new personal document (via multipart/form-data)
export const uploadEmployeeDocument = (employeeId, file, title, token) => {
    const formData = new FormData();
    formData.append("file", file);
    formData.append("title", title);
    return axios.post(`${API_BASE_URL}/${employeeId}/documents/upload`, formData, {
        headers: { ...getAuthHeader(token), "Content-Type": "multipart/form-data" },
    });
};

// Upload a bunch of personal documents
export const uploadEmployeeDocuments = (employeeId, files, title, token) => {
    const formData = new FormData();
    formData.append("files", files);
    formData.append("title", title);
    return axios.post(`${API_BASE_URL}/${employeeId}/documents/uploadMultiple`, formData, {
        headers: { ...getAuthHeader(token), "Content-Type": "multipart/form-data" },
    });
}

// Upload the avatar
export const uploadAvatar = (employeeId, avatar, token) => {
    const formData = new FormData();
    formData.append("file", avatar);
    return axios.put(`${API_BASE_URL}/${employeeId}/avatar`, formData, {
        headers: { ...getAuthHeader(token), "Content-Type": "multipart/form-data" },
    });
}

// Download a personal document (returns blob)
export const downloadEmployeeDocument = (employeeId, documentId, token) => {
    return axios.get(`${API_BASE_URL}/${employeeId}/documents/download`, {
        headers: getAuthHeader(token),
        params: { documentId },
        responseType: "blob",
    });
};

// HR (for HR role) API calls

// Retrieve all employees for HR
export const getAllEmployeesHR = (token) => {
    return axios.get(`${API_BASE_URL}/hr`, {
        headers: getAuthHeader(token),
    });
};

// Search employees by keyword (name criteria)
export const searchEmployeesHR = (keyword, token) => {
    return axios.get(`${API_BASE_URL}/hr/search`, {
        headers: getAuthHeader(token),
        params: { keyword },
    });
};

// Get a single employee’s profile (HR)
export const getEmployeeByIdHR = (employeeId, token) => {
    return axios.get(`${API_BASE_URL}/hr/${employeeId}`, {
        headers: getAuthHeader(token),
    });
};

// Update employee's houseId (HR)
export const updateEmployeeHouseIdHR = (employeeId, houseId, token) => {
    return axios.put(
        `${API_BASE_URL}/hr/${employeeId}`,
        { houseId },
        { headers: { ...getAuthHeader(token), "Content-Type": "application/json" } }
    );
};

// Update a document's comment for an employee (HR)
export const updateEmployeeDocumentCommentHR = (employeeId, documentId, comment, token) => {
    return axios.patch(
        `${API_BASE_URL}/hr/${employeeId}/documents`,
        { documentId, comment },
        { headers: { ...getAuthHeader(token), "Content-Type": "application/json" } }
    );
};