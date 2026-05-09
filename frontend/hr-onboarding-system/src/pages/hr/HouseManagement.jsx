import { useLocation } from 'react-router-dom';

const HouseManagement = () => {
  // // Get the location state when navigating to this page from another page
  const location = useLocation();

  return (
    <>
      <h1>HouseManagement</h1>
      {/* <p>Location State: {location.state}</p> */}
    </>
  );
};

export default HouseManagement;
