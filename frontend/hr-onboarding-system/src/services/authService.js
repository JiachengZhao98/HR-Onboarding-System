import { axiosAuthClient } from '../apis/axiosClient';

export const userLogin = async (credentials) => {
  const response = await axiosAuthClient.post('/login', credentials);
  return response.data;
};

export const register = async (registrationData) => {
  const response = await axiosAuthClient.post('/register', registrationData);
  return response.data;
};

export const generateRegistrationToken = async (emailData) => {
  const response = await axiosAuthClient.post('/generate-token', emailData);
  return response.data;
};

export const validateToken = async () => {
  const token = localStorage.getItem('token');
  const response = await axiosAuthClient.get('/validate', {
    params: { token }
  });
  return response.data;
};

export const getEmailByToken = async (token) => {
  const response = await axiosAuthClient.get('/getemail', {
    params: { token }
  });
  return response.data;
}

export const getEmailByUserId = async (userId) => {
  const response = await axiosAuthClient.get('/getemailbyid', {
    params: { userId }
  });
  return response.data;
}

export const updateUserStatusToActive = async (userId) => {
  const response = await axiosAuthClient.patch('/update-status', null, {
    params: { userId }
  });  
  return response.data;
}