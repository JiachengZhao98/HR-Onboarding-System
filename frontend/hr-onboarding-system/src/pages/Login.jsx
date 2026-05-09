import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useContext } from 'react';
import AuthContext from '../context/AuthContext';
import { userLogin } from '../services/authService';
import { jwtDecode } from 'jwt-decode';

import { getEmployeeByUserId } from '../services/employeeService';
import { getApplicationByEmployeeId } from '../services/applicationService';

const Login = () => {
  const { login, setApplicationStatus } = useContext(AuthContext);

  const [formData, setFormData] = useState({
    usernameOrEmail: '',
    password: ''
  });
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(''); // Clear previous errors
    try {
      const { token } = await userLogin(formData);
      login(token);  // Update auth state
      localStorage.setItem('token', token);
      
      const decoded = jwtDecode(token);
      // console.log("Decoded token in Login.jsx:", decoded);
      const isHR = decoded.authorities?.includes('HR');
      const isActive = decoded.active;
      if(isHR){
        navigate('/hr-home');
        return;
      }

      const userId = decoded.uid;
      const employeeId = (await getEmployeeByUserId(userId, token)).data.id;
      const application = await getApplicationByEmployeeId(employeeId);

      setApplicationStatus(application.status);
      
      if (application.status === 'REJECTED') {
        alert('Your application is rejected. Please revise your info/docs.');
        navigate('/onboarding');
        return;
      }

      if (isActive) {
        // if token says "active: true" => "APPROVED"
        navigate('/home');
      } else if (application.status === 'PENDING') {
        navigate('/pending');
      } else {
        // if it's "OPEN" or something else => go to /onboarding
        navigate('/onboarding');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed');
    }
  };

  return (
    <div className="auth-form">
      <h2>HR Onboarding Login</h2>
      {error && <div className="error-message">{error}</div>}
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Username/Email:</label>
          <input
            type="text"
            value={formData.usernameOrEmail}
            onChange={(e) => setFormData({...formData, usernameOrEmail: e.target.value})}
            required
          />
        </div>
        <div className="form-group">
          <label>Password:</label>
          <input
            type="password"
            value={formData.password}
            onChange={(e) => setFormData({...formData, password: e.target.value})}
            required
          />
        </div>
        <button type="submit">Sign In</button>
      </form>
    </div>
  );
};

export default Login;