import { Outlet } from "react-router-dom";
import Nav from "./Nav";

const Layout = () => {
  return (
    <>
      <Nav />
      <div  className="outlet-container">
        <Outlet/>
      </div>
    </>
  );
};

export default Layout;
