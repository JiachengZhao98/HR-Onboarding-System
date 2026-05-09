import { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { register, getEmailByToken } from '../services/authService';
import { createEmployee } from '../services/employeeService'
import { createApplication } from '../services/applicationService';
import { getAvailableHouseId } from '../services/houseService';
import { jwtDecode } from 'jwt-decode';

const Register = () => {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token');
  const [formData, setFormData] = useState({
    token: token || '',
    username: '',
    password: '',
    email: ''
  });
  const [error, setError] = useState('');
  const navigate = useNavigate();

  // Fetch email using token on component mount
  useEffect(() => {
    if (!token) {
      navigate('/login', { state: { error: 'Registration requires a valid token' } });
    } else {
      getEmailByToken(token).then(data => {
        setFormData(formData => ({ ...formData, email: data || '' })); // Default to empty string if email is undefined
      }).catch(err => {
        setError('Failed to fetch email. Something is wrong with your token');
        setFormData(formData => ({ ...formData, email: '' })); // Default to empty string on error
      });
    }
  }, [token, navigate]);
  

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const { token: newToken } = await register(formData);
      localStorage.setItem('token', newToken);
      
      const decoded = jwtDecode(newToken);
      navigate(decoded.authorities?.includes('HR') ? '/hr-home' : '/home');

      const houseId = await getAvailableHouseId();
      const employeeData = {
        userId: decoded.uid,
        email: formData.email,
        houseId: houseId
      }
      const employee = (await createEmployee(employeeData, newToken)).data;

      await createApplication(employee.id);
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed');
    }
  };

  return (
    <div className="auth-form">
      <h2>Employee Registration</h2>
      {error && <p className="error-message" style={{ color: 'red' }}>{error}</p>}
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Registration Token:</label>
          <input
            type="text"
            value={formData.token}
            disabled
            required
          />
        </div>
        <div className="form-group">
          <label>Username:</label>
          <input
            type="text"
            value={formData.username}
            onChange={(e) => setFormData({...formData, username: e.target.value})}
            required
          />
        </div>
        <div className="form-group">
          <label>Password:</label>
          <input
            type="password"
            value={formData.password}
            onChange={(e) => setFormData({...formData, password: e.target.value})}
            minLength="8"
            required
          />
        </div>
        <div className="form-group">
          <label>Email:</label>
          <input
            type="email"
            value={formData.email}
            disabled
            required
          />
        </div>
        <button type="submit">Register</button>
      </form>
    </div>
  );
};

export default Register;
