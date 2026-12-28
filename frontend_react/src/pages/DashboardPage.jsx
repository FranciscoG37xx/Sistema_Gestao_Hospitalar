import React, { useEffect, useState } from "react";
import {
  getAppointments,
  cancelAppointment,
} from "../services/appointmentsService";
import { Navigate, useNavigate, Link } from "react-router-dom";
import { format } from "date-fns";
import { pt } from "date-fns/locale";
import {
  Plus,
  Clock,
  Calendar,
  CalendarPlus,
  CalendarPlus2,
  ChevronRight,
  Pill,
  FileText,
  Dot,
  Mail,
} from "lucide-react";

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
      <div className="mb-6 flex flex-row items-center justify-between">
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
          <Link to="/schedule">Marcar consulta</Link>
        </div>
      </div>

      <div className="grid grid-cols-8 gap-6">
        <div className="col-span-5">
          {appointments.length === 0 && (
            <div className="flex align-middle items-center gap-4 rounded-2xl bg-linear-to-r from-[#0C5C56] to-teal-700 p-6 shadow-sm tracking-wider relative overflow-hidden">
              <p>Sem consultas marcadas</p>
            </div>
          )}

          {appointments.map((appointment) => (
            <div
              key={appointment.id}
              className="flex align-middle items-center gap-4 rounded-2xl bg-linear-to-r from-[#0C5C56] to-teal-700 p-8 shadow-sm tracking-wider relative overflow-hidden"
            >
              <div className="absolute -top-38 -right-25 h-82 w-82 rounded-full bg-white/5"></div>
              <div className="absolute top-38 -left-45 h-82 w-82 rounded-full bg-white/5"></div>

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
              <div className="flex flex-col gap-1.5 ml-4 items-start align-middle">
                <div className="flex flex-row items-center align-middle">
                  <p className="uppercase text-white/70 text-xs">
                    Próxima consulta
                  </p>
                  <p className="flex flex-row items-center text-xs justify-between bg-emerald-50 text-emerald-600 py-0.5 px-3 font-bold rounded-2xl ml-3">
                    <span className="h-1.5 w-1.5 rounded-full bg-emerald-600 mr-2"></span>
                    <div>
                      {appointment.estado.charAt(0).toUpperCase() +
                        appointment.estado.slice(1).toLowerCase()}
                    </div>
                  </p>
                </div>
                <div className="font-semibold text-white text-2xl">
                  {appointment.especialidade}
                </div>
                <div className="text-white/70 text-xs">
                  com Dr. {appointment.medico}
                </div>
                <div className="text-white mt-2 flex flex-row align-middle items-center gap-1">
                  <Clock size={15} />
                  <div className="text-xs text-white/70">
                    {format(new Date(appointment.horarioConsulta), "HH:mm")} -
                    30 min
                  </div>
                </div>
                <div className="flex flex-row items-center mt-4 gap-6">
                  <button
                    className="flex flex-row items-center gap-2 bg-white py-2 px-4 rounded-lg text-sm font-semibold cursor-pointer"
                    onClick={() => navigate(`/schedule/${appointment.id}`)}
                  >
                    <Calendar size={15} strokeWidth={2.5} />
                    Remarcar
                  </button>

                  <button
                    className="text-sm font-medium text-white/90 cursor-pointer"
                    onClick={() => handleCancelAppointment(appointment.id)}
                  >
                    Cancelar
                  </button>

                  <div className="flex flex-row items-center gap-2 text-xs ml-3 text-white/70">
                    <Mail size={15} strokeWidth={3.5} />
                    Lembrete por email na véspera
                  </div>
                </div>
                {error && <p className="text-white/70">{error}</p>}
              </div>
            </div>
          ))}
        </div>

        <div className="col-span-3 flex flex-col gap-3 bg-white rounded-2xl p-6 shadow-sm">
          <div className="font-bold">Ações rápidas</div>
          <div className="cursor-pointer flex flex-row items-center gap-4 border border-2 border-gray-200 rounded-2xl px-3 py-2">
            <div>
              <CalendarPlus2
                className="font-bold bg-teal-50 text-teal-700 p-2 rounded-lg"
                size={35}
                strokeWidth={2.5}
              />
            </div>
            <div>
              <div className="font-bold text-sm">Marcar uma consulta</div>
              <div className="text-xs text-gray-500">
                Escolha especialidade e horário
              </div>
            </div>
            <div className="ml-auto">
              <ChevronRight className="text-gray-400" />
            </div>
          </div>

          <div className="cursor-pointer flex flex-row items-center gap-4 border border-2 border-gray-200 rounded-2xl px-3 py-2">
            <div>
              <Pill
                className="bg-teal-50 text-teal-700 p-2 rounded-lg"
                size={35}
                strokeWidth={2.5}
              />
            </div>
            <div>
              <div className="font-bold text-sm">Ver / renovar prescrições</div>
              <div className="text-xs text-gray-500">2 prescrições ativas</div>
            </div>
            <div className="ml-auto">
              <ChevronRight className="text-gray-400" />
            </div>
          </div>

          <div className="cursor-pointer flex flex-row items-center gap-4 border border-2 border-gray-200 rounded-2xl px-3 py-2">
            <div>
              <FileText
                className="bg-teal-50 text-teal-700 p-2 rounded-lg"
                size={35}
                strokeWidth={2.5}
              />
            </div>
            <div>
              <div className="font-bold text-sm">Ver histórico clínico</div>
              <div className="text-xs text-gray-500">
                Consultas, exames e diagnósticos
              </div>
            </div>
            <div className="ml-auto">
              <ChevronRight className="text-gray-400" />
            </div>
          </div>
        </div>

        <div className="col-span-4 font-bold bg-white rounded-2xl p-6 shadow-sm">
          Lista de espera
        </div>
        <div className="col-span-4 bg-white font-bold rounded-2xl p-6 shadow-sm">
          Prescrições
        </div>
      </div>
    </div>
  );
}

export default DashboardPage;
