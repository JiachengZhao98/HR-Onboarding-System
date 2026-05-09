import { axiosGatewayClient, axiosHousingClient, axiosEmployeeClient } from "../apis/axiosClient";

export const getAvailableHouseId = async () => {
  const response = await axiosGatewayClient.get(`/housing/available`);
  return response.data;
};

export const getHouseByHouseId = async (houseId) => {
  const response = await axiosHousingClient.get(`/housing/${houseId}`);
  return response.data;
};

export const getEmployeesByHouseId = async (houseId) => {
  const response = await axiosEmployeeClient.get(`/employees/byHouseId/${houseId}`);
  return response.data;
};

export const getEmployeeByEmployeeId = async (employeeId) => {
  const response = await axiosEmployeeClient.get(`/employees/${employeeId}`);
  return response.data;
}

export const getFacilityReportsByHouseId = async (houseId) => {
  const response = await axiosHousingClient.get(`/housing/${houseId}/facilityReports`);
  return response.data;
};

export const createReport = async (facilityId, employeeId, title, description) => {
  try {
    const response = await axiosHousingClient.post(`housing/facilityReports`, {
      facilityId,
      employeeId,
      title,
      description
    });
    return response.data;
  } catch (error) {
    console.error("Error adding report:", error.response?.data || error.message);
  }
}

export const addCommentToFacilityReport = async (facilityReportId, employeeId, comment = null) => {
  try {
    const response = await axiosHousingClient.post(`housing/facilityReportDetail`, {
      facilityReportId,
      employeeId,
      comment
    });
    return response.data;
  } catch (error) {
    console.error("Error adding comment:", error.response?.data || error.message);
  }
};

export const updateComment = async (facilityReportDetailId, comment = null) => {
  try {
    const response = await axiosHousingClient.patch(`housing/facilityReportDetail/${facilityReportDetailId}`, {
      comment
    });
    return response.data;
  } catch (error) {
    console.error("Error update comment:", error.response?.data || error.message);
  }
};


