import React, { useState, useEffect } from "react";
import {
  cancelAppointment,
  getAppointments,
  rescheduleAppointment,
} from "../services/appointmentsService";
import { useNavigate, Link } from "react-router-dom";

function AppointmentsPage() {
  const [appointments, setAppointments] = useState([]);

  const user = JSON.parse(localStorage.getItem("login"));

  const [error, setError] = useState("");

  const navigate = useNavigate();

  console.log(appointments);

  useEffect(() => {
    getAppointments(user.id).then((data) => setAppointments(data));
  }, []);

  const handleCancelAppointment = async (appointmentId) => {
    try {
      await cancelAppointment(appointmentId);
      const data = await getAppointments(user.id);
      setAppointments(data);
    } catch (err) {
      setError(err.response?.data?.message ?? "Sem ligação ao servidor");
    }
  };

  return (
    <div>
      <div>AppointmentsPage</div>
      <Link to="/dashboard">Início</Link>

      <div>Olá, {user?.nome}</div>
      {appointments.length === 0 && <p>Sem consultas marcadas</p>}
      {error && <p>{error}</p>}
      {appointments.map((appointment) => (
        <div key={appointment.id}>
          <p>
            {appointment.estado.charAt(0).toUpperCase() +
              appointment.estado.slice(1).toLowerCase()}{" "}
            {new Date(appointment.horarioConsulta).toLocaleDateString("pt-PT")}{" "}
            {new Date(appointment.horarioConsulta).toLocaleTimeString("pt-PT", {
              hour: "2-digit",
              minute: "2-digit",
            })}
          </p>
          <p>{appointment.medico}</p>
          {appointment.estado === "CANCELADA" ||
            (new Date(appointment.horarioConsulta) > new Date() && (
              <div>
                <button onClick={() => navigate(`/schedule/${appointment.id}`)}>
                  Remarcar
                </button>
                <button onClick={() => handleCancelAppointment(appointment.id)}>
                  Cancelar
                </button>
              </div>
            ))}
        </div>
      ))}
    </div>
  );
}

export default AppointmentsPage;
