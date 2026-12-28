import React, { useState, useEffect } from "react";
import {
  cancelAppointment,
  getAppointments,
  rescheduleAppointment,
} from "../services/appointmentsService";
import { useNavigate, Link } from "react-router-dom";
import { format } from "date-fns";
import { pt } from "date-fns/locale";
import { Plus, CircleX, TriangleAlert } from "lucide-react";
import { set } from "date-fns/fp";

function AppointmentsPage() {
  const [appointments, setAppointments] = useState([]);

  const [tab, setTab] = useState("proximas");

  const now = new Date();
  const proximas = appointments.filter(
    (app) => new Date(app.horarioConsulta) > now && app.estado !== "CANCELADA",
  );
  const anteriores = appointments.filter(
    (app) => new Date(app.horarioConsulta) <= now || app.estado === "CANCELADA",
  );
  const visible = tab === "proximas" ? proximas : anteriores;

  const user = JSON.parse(localStorage.getItem("login"));

  const [error, setError] = useState("");

  const navigate = useNavigate();

  const [appointmentToDelete, setAppointmentToDelete] = useState(null);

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

  {
    appointments;
  }

  return (
    <div className="m-12">
      <div className="mb-6 flex flex-row items-center justify-between">
        <div>
          <div className="text-2xl font-bold mb-1">As minhas consultas</div>
          <div className="text-gray-500">
            Acompanhe, remarque ou cancele as suas consultas.
          </div>
        </div>
        <div className="font-medium flex flex-row items-center bg-teal-700 text-white py-2.5 px-5 rounded-lg gap-2">
          <Plus size={20} />
          <Link to="/schedule">Marcar nova consulta</Link>
        </div>
      </div>
      {error && <p className="mb-4 text-red-600">{error}</p>}
      <div className="mb-6 flex w-fit gap-1 rounded-lg bg-gray-100 p-1">
        <button
          onClick={() => setTab("proximas")}
          className={`cursor-pointer rounded-md px-4 py-2 text-sm ${
            tab === "proximas"
              ? "bg-white font-semibold shadow-sm"
              : "text-gray-500"
          }`}
        >
          Próximas ({proximas.length})
        </button>
        <button
          onClick={() => setTab("anteriores")}
          className={`cursor-pointer rounded-md px-4 py-2 text-sm ${
            tab === "anteriores"
              ? "bg-white font-semibold shadow-sm"
              : "text-gray-500"
          }`}
        >
          Anteriores
        </button>
      </div>
      <div className="overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm">
        <table className="w-full text-left">
          <thead className="bg-gray-50 text-xs uppercase text-gray-500">
            <tr>
              <th className="px-6 py-3">Data e Hora</th>
              <th className="px-6 py-3">Especialidade</th>
              <th className="px-6 py-3">Médico</th>
              <th className="px-6 py-3">Estado</th>
              <th className="px-6 py-3 text-right">Ações</th>
            </tr>
          </thead>
          <tbody>
            {visible.map((app) => (
              <tr key={app.id} className="border-t border-gray-200">
                <td className="px-6 py-4 font-bold">
                  {format(new Date(app.horarioConsulta), "E',' d MMM", {
                    locale: pt,
                  })}
                  <div className="text-sm text-gray-500 font-normal">
                    {" "}
                    {format(new Date(app.horarioConsulta), "HH:mm ' - '", {
                      locale: pt,
                    })}
                    {app.tempoConsulta} min
                  </div>
                </td>
                <td className="px-6 py-4">{app.especialidade}</td>
                <td className="px-6 py-4">Dr. {app.medico}</td>
                <td className="px-6 py-4">
                  <div className="flex w-fit items-center gap-2 rounded-2xl bg-emerald-50 px-3 py-0.5 text-xs font-bold text-emerald-600">
                    <span className="h-1.5 w-1.5 rounded-full bg-emerald-600"></span>
                    {app.estado.charAt(0).toUpperCase() +
                      app.estado.slice(1).toLowerCase()}
                  </div>
                </td>
                <td className="px-6 py-4 text-right">
                  {app.estado === "AGENDADA" &&
                    new Date(app.horarioConsulta) > new Date() && (
                      <div className="flex justify-end gap-4">
                        <button
                          className="cursor-pointer rounded-lg border border-gray-300 px-3 py-1.5 text-sm font-semibold"
                          onClick={() => navigate(`/schedule/${app.id}`)}
                        >
                          Remarcar
                        </button>
                        <button
                          className="cursor-pointer rounded-lg bg-red-50 px-3 py-1.5 text-sm font-semibold text-red-600"
                          onClick={() => setAppointmentToDelete(app)}
                        >
                          Cancelar
                        </button>
                      </div>
                    )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {appointmentToDelete && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-md rounded-2xl bg-white p-7 shadow-lg">
            <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-red-50 text-red-600">
              <CircleX size={24} />
            </div>

            <h2 className="mt-5 text-xl font-bold">
              Cancelar a consulta de{" "}
              {format(new Date(appointmentToDelete.horarioConsulta), "d MMM", {
                locale: pt,
              })}
              ?
            </h2>

            <p className="mt-2 text-sm leading-relaxed text-gray-500">
              A consulta de {appointmentToDelete.especialidade} de{" "}
              {format(
                new Date(appointmentToDelete.horarioConsulta),
                "EEEE, d 'de' MMMM, 'às' HH:mm",
                { locale: pt },
              )}
              , será cancelada.
            </p>

            <div className="mt-4 flex items-start gap-3 rounded-xl bg-orange-50 p-4 text-sm text-orange-700">
              <TriangleAlert size={18} className="mt-0.5 shrink-0" />
              <p>
                Esta ação não pode ser desfeita. O horário fica disponível para
                outros pacientes.
              </p>
            </div>

            <div className="mt-6 flex gap-3">
              <button
                className="flex-1 cursor-pointer rounded-lg border-2 border-gray-300 py-3 text-sm font-semibold"
                onClick={() => setAppointmentToDelete(null)}
              >
                Manter consulta
              </button>
              <button
                className="flex-1 cursor-pointer rounded-lg bg-red-600 py-3 text-sm font-semibold text-white"
                onClick={async () => {
                  await handleCancelAppointment(appointmentToDelete.id);
                  setAppointmentToDelete(null);
                }}
              >
                Sim, cancelar
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
export default AppointmentsPage;
