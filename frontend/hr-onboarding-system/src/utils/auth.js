import {jwtDecode} from "jwt-decode";

export const getUserRole = () => {
  const token = localStorage.getItem("token");
  if (!token) return null;

  try {
    const decoded = jwtDecode(token);
    // console.log('authorities', decoded.authorities)
    return decoded.authorities?.includes("HR") ? "HR" : "EMPLOYEE";
  } catch (error) {
    console.error("Invalid Token", error);
    return null;
  }
};
