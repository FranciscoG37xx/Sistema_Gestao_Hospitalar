import { Navigate } from "react-router-dom";

function AlreadyLogged({ children }) {
  const user = JSON.parse(localStorage.getItem("login"));

  if (user) {
    return <Navigate to="/dashboard" />;
  }

  return children;
}

export default AlreadyLogged;
