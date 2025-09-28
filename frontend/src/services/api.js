import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || '/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const paymentService = {
  calculatePayments: async (request) => {
    const response = await api.post('/payments/calculate', request);
    return response.data;
  },

  recalculateWithCustomPayments: async (originalRequest, additionalPayments) => {
    // Convert additional payments to the format expected by the backend
    const additionalPrincipalPayments = additionalPayments.map(payment => ({
      periodNumber: payment.periodNumber,
      additionalPrincipalPayment: payment.additionalPayment
    }));
    
    // Create a new request with the additional payments included
    const updatedRequest = {
      ...originalRequest,
      additionalPrincipalPayments: additionalPrincipalPayments
    };
    
    console.log('API Service - Sending request:', updatedRequest);
    try {
      const response = await api.post('/payments/calculate', updatedRequest);
      console.log('API Service - Received response:', response.data);
      console.log('API Service - Response status:', response.status);
      return response.data;
    } catch (error) {
      console.error('API Service - Error:', error);
      console.error('API Service - Error response:', error.response);
      throw error;
    }
  }
};

export default api;
