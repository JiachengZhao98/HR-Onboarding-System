import { axiosEmailClient } from '../apis/axiosClient';

export const sendRegistrationTokenEmail = async (emailData) => {
    const response = await axiosEmailClient.post('/email/send-registration', emailData);
    return response.data;
};

export const sendApplicationApproveEmail = async (appId) => {
    const response = await axiosEmailClient.post(`/email/approve/${appId}`);
    return response.data;
}

export const sendApplicationRejectEmail = async (appId) => {
    const response = await axiosEmailClient.post(`/email/reject/${appId}`);
    return response.data;
}

export const sendI20ReceiptEmail = async (appId) => {
    const response = await axiosEmailClient.post(`/email/i20/${appId}`);
    return response.data;
}

export const sendOptReceiptEmail = async (appId) => {
    const response = await axiosEmailClient.post(`/email/opt-receipt/${appId}`);
    return response.data;
}

export const sendEadReceiptEmail = async (appId) => {
    const response = await axiosEmailClient.post(`/email/opt-ead/${appId}`);
    return response.data;
}