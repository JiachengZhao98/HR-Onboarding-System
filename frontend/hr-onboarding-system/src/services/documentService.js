import { axiosGatewayClient } from "../apis/axiosClient";

export const getApplicationDocuments = async (type) => {
  const response = await axiosGatewayClient.get(`/documents/type/${type}`);
  return response.data;
};
