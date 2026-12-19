import React, { useEffect, useState } from "react";
import { getAppointments } from "../services/appointmentsService";

function Dashboard() {
  const [appointments, setAppointments] = useState([]);
  const user = JSON.parse(localStorage.getItem("login"));

  useEffect(() => {
    user && getAppointments(user.id).then((data) => setAppointments(data));
  }, [user]);

  return (
    <div>
      {user && <div>Olá, {user.nome}</div>}
      {appointments.length === 0 && <p>Sem consultas marcadas</p>}
      {appointments.map((appointment) => (
        <p key={appointment.id}>
          {appointment.estado} {appointment.horarioConsulta}{" "}
        </p>
      ))}
    </div>
  );
}

export default Dashboard;
