import React, { useEffect, useState } from "react";
import { getAppointments } from "../services/appointmentsService";
import { Navigate, useNavigate, Link } from "react-router-dom";

function DashboardPage() {
  const [appointments, setAppointments] = useState([]);
  const user = JSON.parse(localStorage.getItem("login"));
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem("login");
    navigate("/");
  };

  useEffect(() => {
    user && getAppointments(user.id).then((data) => setAppointments(data));
  }, []);

  if (!user) {
    return <Navigate to="/" />;
  }

  if (user?.perfil !== "PACIENTE") {
    return (
      <div>
        {user?.nome}, por favor faz login na tua aplicação desktop dirigida para{" "}
        {user?.perfil}
        <div>
          <button onClick={handleLogout}>Terminar sessão</button>
        </div>
      </div>
    );
  }

  return (
    <div>
      {user && <div>Olá, {user?.nome}</div>}
      {appointments.length === 0 && <p>Sem consultas marcadas</p>}
      {appointments.map((appointment) => (
        <p key={appointment.id}>
          {appointment.estado} {appointment.horarioConsulta}{" "}
        </p>
      ))}
      <Link to="/schedule">Agendar consulta</Link>
      <div>
        <button onClick={handleLogout}>Terminar sessão</button>
      </div>
    </div>
  );
}

export default DashboardPage;
