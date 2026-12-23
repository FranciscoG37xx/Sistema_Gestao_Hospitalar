import React, { useEffect, useState } from "react";
import {
  getAppointments,
  cancelAppointment,
} from "../services/appointmentsService";
import { Navigate, useNavigate, Link } from "react-router-dom";
import { format } from "date-fns";
import { pt } from "date-fns/locale";
import { Plus, Clock, Calendar } from "lucide-react";

function DashboardPage() {
  const [appointments, setAppointments] = useState([]);
  const [appointmentCount, setAppointmentCount] = useState(0);
  const user = JSON.parse(localStorage.getItem("login"));
  const navigate = useNavigate();

  const [error, setError] = useState("");

  const handleLogout = () => {
    localStorage.removeItem("login");
    navigate("/");
  };

  const getClosest = async () => {
    const res = await getAppointments(user.id);
    const now = new Date();
    const filtered = res
      .filter(
        (appointment) =>
          new Date(appointment.horarioConsulta) >= now &&
          appointment.estado === "AGENDADA",
      )
      .sort(
        (a, b) => new Date(a.horarioConsulta) - new Date(b.horarioConsulta),
      );
    const sliced = filtered.slice(0, 1);

    setAppointments(sliced);
    setAppointmentCount(filtered.length);
  };

  useEffect(() => {
    getClosest();
  }, []);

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

  const handleCancelAppointment = async (appointmentId) => {
    try {
      await cancelAppointment(appointmentId);
      await getClosest();
    } catch (err) {
      setError(err.response?.data?.message ?? "Sem ligação ao servidor");
    }
  };

  return (
    <div className="m-12">
      <div className="flex flex-row items-center justify-between">
        <div>
          <div className="text-2xl font-bold mb-1">Bom dia, {user?.nome}</div>
          {appointmentCount === 1 && (
            <div className="mb-6">Tem {appointmentCount} consulta marcada.</div>
          )}
          {appointmentCount > 1 && (
            <div className="mb-6">
              Tem {appointmentCount} consultas marcadas.
            </div>
          )}
        </div>
        <div className="font-medium flex flex-row items-center bg-teal-700 text-white py-2.5 px-5 rounded-lg gap-2">
          <Plus size={20} />
          <Link className="" to="/schedule">
            Marcar consulta
          </Link>
        </div>
      </div>
      {appointments.length === 0 && <p>Sem consultas marcadas</p>}

      {appointments.map((appointment) => (
        <div
          key={appointment.id}
          className="flex align-middle items-center gap-4 rounded-2xl bg-linear-to-r from-[#0C5C56] to-teal-700 p-6 shadow-sm tracking-wider relative overflow-hidden"
        >
          <div className="absolute -top-28 -right-20 h-64 w-64 rounded-full bg-white/5"></div>
          <div className="flex flex-col align-middle items-center self-start gap-0.5 bg-white/15 rounded-lg bg-opacity-0 py-4 px-8">
            <div className="text-xs text-white/70">
              {format(new Date(appointment.horarioConsulta), "E", {
                locale: pt,
              }).toUpperCase()}
            </div>
            <div className="text-2xl text-white font-bold">
              {format(new Date(appointment.horarioConsulta), "d", {
                locale: pt,
              })}
            </div>
            <div className="text-xs text-white/70">
              {format(new Date(appointment.horarioConsulta), "MMM", {
                locale: pt,
              }).toUpperCase()}
            </div>
          </div>
          <div className="flex flex-col gap-0.5 items-start align-middle">
            <div className="flex flex-row items-center align-middle">
              <p className="uppercase text-white/70 text-xs">
                Próxima consulta
              </p>
              <p className="text-sm bg-emerald-50 text-emerald-600 py-0.5 px-3 rounded-2xl ml-3">
                {appointment.estado.charAt(0).toUpperCase() +
                  appointment.estado.slice(1).toLowerCase()}
              </p>
            </div>
            <div className="font-semibold text-white text-xl">
              {appointment.especialidade}
            </div>
            <div className="text-white/70 text-xs">
              com Dr. {appointment.medico}
            </div>
            <div className="text-white mt-2 flex flex-row align-middle items-center gap-1">
              <Clock size={15} />
              <div className="text-xs text-white/70">
                {" "}
                {format(new Date(appointment.horarioConsulta), "h:m", {
                  locale: pt,
                }).toUpperCase()}
              </div>
            </div>
            <div className="flex flex-row items-center mt-4 gap-6">
              <div className="flex flex-row items-center gap-2 bg-white py-1 px-3 rounded-lg text-sm font-semibold">
                <Calendar size={15} />
                <button onClick={() => navigate(`/schedule/${appointment.id}`)}>
                  Remarcar
                </button>
              </div>
              <div>
                <button
                  className="text-sm font-medium text-white/90"
                  onClick={() => handleCancelAppointment(appointment.id)}
                >
                  Cancelar
                </button>
                {error && <p className="text-white/70">{error}</p>}
              </div>
            </div>
          </div>
        </div>
      ))}
    </div>
  );
}

export default DashboardPage;
