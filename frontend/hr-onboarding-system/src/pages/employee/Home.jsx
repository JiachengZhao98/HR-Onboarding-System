import { useLocation } from 'react-router-dom';

const Home = () => {
  // // Get the location state when navigating to this page from another page
  const location = useLocation();

  return (
    <>
      <h1>Home</h1>
      {/* <p>Location State: {location.state}</p> */}
    </>
  );
};

export default Home;
