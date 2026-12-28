import React, { useState, useEffect } from "react";
import { getSpecialties } from "../services/specialtiesService";
import { getDoctors } from "../services/doctorsService";
import { getSlots } from "../services/slotsService";
import {
  createAppointment,
  rescheduleAppointment,
} from "../services/appointmentsService";
import { Navigate, useNavigate, useParams, Link } from "react-router-dom";
import { format, addDays, startOfWeek } from "date-fns";
import { pt } from "date-fns/locale";
import {
  ChevronLeft,
  ChevronRight,
  HeartPulse,
  Stethoscope,
} from "lucide-react";

function CreateAppointmentPage() {
  const [specialties, setSpecialties] = useState([]);
  const [selectedSpecialties, setSelectedSpecialties] = useState("");

  const today = new Date();

  const [week, setWeek] = useState(0);
  const monday = startOfWeek(new Date(), { weekStartsOn: 1 });
  const days = [0, 1, 2, 3, 4].map((n) => addDays(monday, n + week * 5));

  const [doctors, setDoctors] = useState([]);
  const [selectedDoctors, setSelectedDoctors] = useState("");

  const [date, setDate] = useState("");
  const [slots, setSlots] = useState([]);
  const [selectedSlots, setSelectedSlots] = useState(null);

  const navigate = useNavigate();

  const [error, setError] = useState("");

  const { appointmentId } = useParams();

  const user = JSON.parse(localStorage.getItem("login"));

  const filteredDoctors = doctors.filter((d) =>
    d.especialidades.includes(selectedSpecialties),
  );

  useEffect(() => {
    getSpecialties().then((data) => setSpecialties(data));
    getDoctors().then((data) => setDoctors(data));
  }, []);

  useEffect(() => {
    if (!selectedDoctors || !date) return;
    getSlots(selectedDoctors, date).then((data) => setSlots(data));
  }, [selectedDoctors, date]);

  const handleAppointment = async (e) => {
    e.preventDefault();
    setError("");
    try {
      if (appointmentId) {
        await rescheduleAppointment(appointmentId, selectedSlots.id);
      } else {
        await createAppointment(selectedSlots.id, user.id, selectedSpecialtyId);
      }
      navigate("/appointments");
    } catch (err) {
      setError(err.response?.data?.message ?? "Sem ligação ao servidor");
    }
  };

  const handleSpecialityChange = (e) => {
    setSelectedSpecialties(e.target.value);
    setSelectedDoctors("");
    setSlots([]);
    setSelectedSlots(null);
  };

  const handleDoctorChange = (e) => {
    setSelectedDoctors(e.target.value);
    setDate("");
    setSlots([]);
    setSelectedSlots(null);
  };

  const handleDateChange = (value) => {
    setDate(value);
    setSlots([]);
    setSelectedSlots(null);
  };

  const selectedDoctor = doctors.find((d) => d.id === Number(selectedDoctors));
  const selectedSpecialtyId = specialties.find(
    (s) => s.nome === selectedSpecialties,
  )?.id;

  console.log(selectedSpecialtyId);

  return (
    <div>
      <div className="bg-gray-50 p-8">
        <h1 className="text-3xl font-bold mb-2">Marcar consulta</h1>
        <h3 className="text-gray-500 font-medium">
          Escolha a especialidade, o dia e o horário que lhe dá mais jeito.
        </h3>
        <div className="mt-6 grid gap-6 lg:grid-cols-3">
          <div className="space-y-6 lg:col-span-2">
            {specialties.length === 0 && (
              <p>
                De momento não existem médicos com nenhuma especialidade neste
                hospital.
              </p>
            )}
            <div className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
              <div className="mb-5 font-extrabold">
                1 - Especialidade e médico
              </div>
              <div className="grid gap-4 md:grid-cols-2">
                <div>
                  <div className="mb-2 font-semibold">Especialidade</div>

                  <div className="relative">
                    <HeartPulse
                      size={18}
                      strokeWidth={2.75}
                      className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 pointer-events-none"
                    />
                    <select
                      className=" w-full rounded-lg border border-gray-300 p-3 pl-8"
                      value={selectedSpecialties}
                      onChange={handleSpecialityChange}
                    >
                      <HeartPulse />
                      <option value="">Escolhe uma especialidade</option>
                      {specialties.map((specialty) => (
                        <option key={specialty.id} value={specialty.nome}>
                          {specialty.nome}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>
                <div>
                  <div className="mb-2 font-semibold">Médico</div>
                  <div className="relative">
                    <Stethoscope
                      size={18}
                      className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 pointer-events-none"
                      strokeWidth={2.75}
                    />

                    <select
                      className=" w-full rounded-lg border border-gray-300 p-3 pl-10"
                      value={selectedDoctors}
                      onChange={handleDoctorChange}
                    >
                      <option value="">Escolhe um médico</option>
                      {filteredDoctors.map((doctor) => (
                        <option key={doctor.id} value={doctor.id}>
                          {doctor.nome}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>
              </div>
            </div>

            <div className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
              <div className="flex flex-row justify-between items-center mb-5">
                <div className="font-extrabold">2 - Data e hora</div>
                <div className="flex flex-row items-center gap-3">
                  <div>
                    Semana de {format(days[0], "d", { locale: pt })} a{" "}
                    {format(days[4], "d MMM", { locale: pt })}
                  </div>
                  <button
                    className="cursor-pointer rounded-lg border border-gray-300 p-2"
                    onClick={() => {
                      setWeek(week - 1);
                      handleDateChange("");
                    }}
                  >
                    <ChevronLeft size={16} />
                  </button>
                  <button
                    className="cursor-pointer rounded-lg border border-gray-300 p-2"
                    onClick={() => {
                      setWeek(week + 1);
                      handleDateChange("");
                    }}
                  >
                    <ChevronRight size={16} />
                  </button>
                </div>
              </div>
              <div className="grid grid-cols-5 gap-4">
                {days.map((day) => {
                  const value = format(day, "yyyy-MM-dd");

                  return (
                    <button
                      key={value}
                      onClick={() => handleDateChange(value)}
                      className={
                        date === value
                          ? "bg-teal-700 text-white rounded-lg border py-3"
                          : "bg-white border rounded-lg border-gray-300 border-1 cursor-pointer py-3"
                      }
                    >
                      <div
                        className={`text-sm ${
                          date === value ? "text-white/70" : "text-gray-400"
                        }`}
                      >
                        {format(new Date(value), "E", {
                          locale: pt,
                        })}
                      </div>
                      <div className="font-bold">{format(day, "d")}</div>
                    </button>
                  );
                })}
              </div>

              {slots.length > 0 && (
                <div>
                  <hr className="h-px my-8 bg-gray-300 border-0" />
                  <div className="mt-4 flex flex-wrap gap-3">
                    <div className="w-full mb-3 font-semibold">
                      Horários livres -{" "}
                      {format(new Date(slots[0].inicio), "EEEE, d 'de' MMMM", {
                        locale: pt,
                      })}
                      :
                    </div>
                    {slots.map((slot) => (
                      <div>
                        <button
                          key={slot.id}
                          className={`cursor-pointer rounded-lg border px-5 py-2 ${
                            selectedSlots?.id === slot.id
                              ? "border-2 border-teal-700 bg-teal-50 text-teal-700 font-bold"
                              : "border-gray-300"
                          }`}
                          onClick={() => setSelectedSlots(slot)}
                        >
                          {new Date(slot.inicio).toLocaleTimeString("pt-PT", {
                            hour: "2-digit",
                            minute: "2-digit",
                          })}
                        </button>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>
          <div className="h-fit rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
            <h2 className="mb-4 text-lg font-bold">Resumo da marcação</h2>
            {!selectedSlots && (
              <div>Por-favor, preenche os devidos campos.</div>
            )}
            {doctors && selectedSlots && (
              <div className="flex flex-col gap-4">
                <div>
                  <div className="font-light text-gray-500 text-sm">
                    Especialidade
                  </div>
                  <div className="font-semibold">{selectedSpecialties}</div>
                </div>
                <div>
                  <div className="font-light text-gray-500 text-sm">Médico</div>
                  <div className="font-semibold">
                    Dr. {selectedDoctor?.nome}
                  </div>
                </div>
                <div>
                  <div className="font-light text-gray-500 text-sm">
                    Data e hora
                  </div>
                  <div className="font-semibold">
                    {format(
                      new Date(selectedSlots.inicio),
                      "E',' d MMM '-' HH:mm",
                      {
                        locale: pt,
                      },
                    )}
                  </div>
                </div>
                <hr className="h-px my-4 bg-gray-300 border-0" />
                <div className="bg-blue-100 p-4 rounded-lg text-blue-600 text-sm font-medium">
                  Receberá um email de confirmação e um lembrete 24 horas antes.
                </div>
              </div>
            )}
            <button
              disabled={!selectedSlots}
              onClick={handleAppointment}
              className={`mt-6 w-full rounded-lg bg-teal-700 p-3 font-semibold text-white ${
                !selectedSlots
                  ? "cursor-not-allowed opacity-50"
                  : "cursor-pointer"
              }`}
            >
              Confirmar marcação
            </button>

            {error && <p>{error}</p>}
          </div>
        </div>
      </div>
    </div>
  );
}

export default CreateAppointmentPage;
