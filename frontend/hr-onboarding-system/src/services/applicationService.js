import { axiosGatewayClient } from "../apis/axiosClient";

export const getAllApplications = async () => {
    const response = await axiosGatewayClient.get(`/applications`);
    return response.data;
};

export const getApplicationById = async (appId) => {
    const response = await axiosGatewayClient.get(`/applications/${appId}`);
    return response.data;
}

export const updateApplicationStatus = async (appId, status, comment = null) => {
    try {
        const response = await axiosGatewayClient.patch(`/applications/${appId}/status`, {
            status,
            comment
        });
        return response.data;
    } catch (error) {
        console.error("Error updating status:", error.response?.data || error.message);
    }
};

export const updateApplicationToPending = async (appId) => {
    try {
        const response = await axiosGatewayClient.patch(`/applications/${appId}`);
        return response.data;
    } catch (error) {
        console.error("Error updating status:", error.response?.data || error.message);
    }
}

export const createApplication = async (employeeId) => {
    const response = await axiosGatewayClient.post(`/applications/onboarding/${employeeId}`);
    return response.data;
}

export const createOptApplication = async (employeeId) => {
    const response = await axiosGatewayClient.post(`/applications/opt/${employeeId}`);
    return response.data;
}

export const getApplicationByEmployeeId = async (employeeId) => {
    const response = await axiosGatewayClient.get(`/applications/onboarding/${employeeId}`);
    return response.data;
}

export const getOptApplicationByEmployeeId = async (employeeId) => {
    const response = await axiosGatewayClient.get(`/applications/opt/${employeeId}`);
    return response.data;
}