import React, { useEffect, useState } from "react";
import {
  getAppointments,
  cancelAppointment,
} from "../services/appointmentsService";
import { Navigate, useNavigate, Link } from "react-router-dom";
import { getPrescriptions } from "../services/prescriptionsService";
import { format, differenceInCalendarDays } from "date-fns";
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
  RefreshCw,
} from "lucide-react";

function DashboardPage() {
  const [appointments, setAppointments] = useState([]);
  const [appointmentCount, setAppointmentCount] = useState(0);
  const user = JSON.parse(localStorage.getItem("login"));
  const navigate = useNavigate();

  const [error, setError] = useState("");
  const [prescriptions, setPrescriptions] = useState([]);
  const [prescriptionsError, setPrescriptionsError] = useState("");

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

  const getDays = (p) =>
    differenceInCalendarDays(new Date(p.validade), new Date());

  const getValidade = (p) => {
    if (getDays(p) === 0) return "Termina hoje";
    if (getDays(p) === 1) return "Termina amanhã";
    if (getDays(p) <= 7) return `Termina em ${getDays(p)} dias`;
    return `Válida até ${format(new Date(p.validade), "d MMM yyyy", { locale: pt })}`;
  };

  const getActivePrescriptions = async () => {
    try {
      const res = await getPrescriptions(user.id);
      const active = res
        .filter(
          (p) =>
            getDays(p) >= 0 && p.estado !== "ANULADA" && p.estado !== "RASCUNHO",
        )
        .sort((a, b) => new Date(a.validade) - new Date(b.validade));

      setPrescriptions(active);
    } catch (err) {
      setPrescriptionsError(
        err.response?.data?.message ?? "Sem ligação ao servidor",
      );
    }
  };

  useEffect(() => {
    getClosest();
    getActivePrescriptions();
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
            <div className="relative flex h-full items-center gap-6 overflow-hidden rounded-2xl bg-linear-to-r from-[#0C5C56] to-teal-700 p-8 shadow-sm">
              <div className="absolute -top-38 -right-25 h-82 w-82 rounded-full bg-white/5"></div>
              <div className="absolute top-38 -left-45 h-82 w-82 rounded-full bg-white/5"></div>

              <div className="relative rounded-2xl bg-white/15 p-5 text-white">
                <CalendarPlus2 size={40} strokeWidth={1.5} />
              </div>
              <div className="relative flex flex-col items-start">
                <p className="text-xs tracking-wider text-white/70 uppercase">
                  Próxima consulta
                </p>
                <div className="mt-1 text-2xl font-semibold text-white">
                  Sem consultas marcadas
                </div>
                <p className="mt-2 max-w-sm text-sm text-white/70">
                  Para marcar uma consulta, escolha a especialidade, o médico e o
                  horário que lhe for mais conveniente.
                </p>
              </div>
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
              <Pill
                className="bg-teal-50 text-teal-700 p-2 rounded-lg"
                size={35}
                strokeWidth={2.5}
              />
            </div>
            <div>
              <div className="font-bold text-sm">Ver / renovar prescrições</div>
              <div className="text-xs text-gray-500">
                {prescriptions.length}{" "}
                {prescriptions.length === 1
                  ? "prescrição ativa"
                  : "prescrições ativas"}
              </div>
            </div>
            <div className="ml-auto">
              <ChevronRight className="text-gray-400" />
            </div>
          </div>

          <Link
            to="/history"
            className="cursor-pointer flex flex-row items-center gap-4 border border-2 border-gray-200 rounded-2xl px-3 py-2"
          >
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
                Consultas, diagnósticos e notas clínicas
              </div>
            </div>
            <div className="ml-auto">
              <ChevronRight className="text-gray-400" />
            </div>
          </Link>
        </div>

        <div className="col-span-4 font-bold bg-white rounded-2xl p-6 shadow-sm">
          Lista de espera
        </div>
        <div className="col-span-4 bg-white rounded-2xl p-6 shadow-sm">
          <div className="flex items-center justify-between">
            <div className="font-bold">Prescrições</div>
            <Link
              to="/prescriptions"
              className="text-sm font-medium text-teal-700"
            >
              Ver todas
            </Link>
          </div>

          {prescriptionsError && (
            <p className="mt-4 text-sm text-red-600">{prescriptionsError}</p>
          )}

          {prescriptions.length === 0 && !prescriptionsError && (
            <p className="mt-4 text-sm text-gray-500">
              Sem prescrições ativas.
            </p>
          )}

          <div className="mt-2 divide-y divide-gray-200">
            {prescriptions.slice(0, 2).map((p) => (
              <div key={p.id} className="flex items-center gap-4 py-5">
                <div className="rounded-lg bg-teal-50 p-2.5 text-teal-700">
                  <Pill size={22} />
                </div>
                <div>
                  <div className="font-semibold">
                    {p.linhaPrescricaoDTO
                      .map(
                        (line) =>
                          `${line.nomeMedicamento} ${line.dosagemMedicamento}`,
                      )
                      .join(", ")}
                  </div>
                  <div className="text-sm text-gray-500">{getValidade(p)}</div>
                </div>
                {p.renovavel ? (
                  <button
                    className="ml-auto flex shrink-0 cursor-pointer items-center gap-2 rounded-lg border border-gray-300 px-3 py-2 text-sm font-medium shadow-sm"
                    onClick={() => navigate("/prescriptions")}
                  >
                    <RefreshCw size={16} />
                    Pedir renovação
                  </button>
                ) : (
                  <div className="ml-auto flex shrink-0 items-center gap-2 rounded-2xl bg-gray-100 px-3 py-1 text-xs font-semibold text-gray-500">
                    <span className="h-1.5 w-1.5 rounded-full bg-current"></span>
                    Não renovável
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}

export default DashboardPage;
