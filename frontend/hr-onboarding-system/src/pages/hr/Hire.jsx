import { useState, useEffect } from 'react';
import { sendRegistrationTokenEmail } from '../../services/emailService';
import { getAllApplications } from '../../services/applicationService';
import ApplicationTable from '../../components/ApplicationTable';

const Hire = () => {
  // const { token } = useContext(AuthContext);
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [sendStatus, setSendStatus] = useState('');
  const [applications, setApplications] = useState([]);

  useEffect(() => {
    getAllApplications()
      .then(data => setApplications(data))
      .catch(error => console.error("Error fetching applications:", error));
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSendStatus('');
    setIsSubmitting(true);

    try {
      // const decoded = jwtDecode(token);
      const result = await sendRegistrationTokenEmail({
        recipientEmail: email,
        // createdBy: decoded.sub
      });

      setSendStatus(result);
      alert('Token is sent to: ' + email);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to generate and send token');
      setEmail('');
    } finally {
      setIsSubmitting(false);
    }
  };

  const updateApplicationLocally = (updatedApp) => {
    setApplications(prevApps =>
      prevApps.map(app => app.id === updatedApp.id ? updatedApp : app)
    );
  };


  return (
    <>
      <div className="hire-container">
        <h2>Generate and Send Registration Token</h2>
        {error && <div className="error-message">{error}</div>}
        {sendStatus && <div className="success-message">{sendStatus}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Employee Email:</label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              disabled={isSubmitting}
            />
          </div>
          <button type="submit" disabled={isSubmitting}>
            {isSubmitting ? 'Processing...' : 'Generate & Send Token'}
          </button>
        </form>
      </div>
      <ApplicationTable applications={applications} applicationType="ONBOARDING" updateApplicationLocally={updateApplicationLocally} />
    </>
  );
};

export default Hire;