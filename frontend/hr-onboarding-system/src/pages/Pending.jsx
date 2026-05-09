import { useLocation } from 'react-router-dom';

const Pending = () => {
  // // Get the location state when navigating to this page from another page
  const location = useLocation();

  return (
    <>
      <h1>Please wait for HR to review your application</h1>
      {/* <p>Location State: {location.state}</p> */}
    </>
  );
};

export default Pending;