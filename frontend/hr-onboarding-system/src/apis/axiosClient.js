import axios from 'axios';

function createAxiosClient(baseURL) {
  const client = axios.create({
    baseURL: baseURL,
    headers: {
      'Content-Type': 'application/json'
    }
  });

  // Add JWT to all requests if available
  client.interceptors.request.use(config => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  });

  return client;
}

// Export clients for each service
export const axiosAuthClient = createAxiosClient('http://localhost:9005');
export const axiosEmailClient = createAxiosClient('http://localhost:9004');
export const axiosHousingClient = createAxiosClient('http://localhost:9003');
export const axiosEmployeeClient = createAxiosClient('http://localhost:9001');
export const axiosGatewayClient = createAxiosClient('http://localhost:9000'); // this works for all services connected to gateway, make sure there are no CORS configurations in services

