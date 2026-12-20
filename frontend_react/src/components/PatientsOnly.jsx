import { Navigate } from "react-router-dom";

function PatientsOnly({ children }) {
  const user = JSON.parse(localStorage.getItem("login"));

  if (!user) {
    return <Navigate to="/" />;
  }

  return children;
}

export default PatientsOnly;
