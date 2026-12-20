import React, { useState, useEffect } from "react";
import { getSpecialties } from "../services/specialtiesService";
import { getDoctors } from "../services/doctorsService";
import { getSlots } from "../services/slotsService";
import {
  createAppointment,
  rescheduleAppointment,
} from "../services/appointmentsService";
import { Navigate, useNavigate, useParams } from "react-router-dom";

function CreateAppointmentPage() {
  const [specialties, setSpecialties] = useState([]);
  const [selectedSpecialty, setSelectedSpecialty] = useState("");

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
    d.especialidades.includes(selectedSpecialty),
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
        await createAppointment(selectedSlots.id, user.id);
      }
      navigate("/appointments");
    } catch (err) {
      setError(err.response?.data?.message ?? "Sem ligação ao servidor");
    }
  };

  const handleSpecialityChange = (e) => {
    setSelectedSpecialty(e.target.value);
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

  const handleDateChange = (e) => {
    setDate(e.target.value);
    setSlots([]);
    setSelectedSlots(null);
  };

  console.log(slots);
  console.log(selectedSlots);

  return (
    <div>
      <h1>Agendar</h1>
      {specialties.length === 0 && (
        <p>
          De momento não existem médicos com nenhuma especialidade neste
          hospital.
        </p>
      )}
      <div>Especialidade:</div>
      <select value={selectedSpecialty} onChange={handleSpecialityChange}>
        <option value="">Escolhe uma especialidade</option>
        {specialties.map((specialty) => (
          <option key={specialty.id} value={specialty.nome}>
            {specialty.nome}
          </option>
        ))}
      </select>
      <div>Médico:</div>
      <select value={selectedDoctors} onChange={handleDoctorChange}>
        <option value="">Escolhe um médico</option>
        {filteredDoctors.map((doctor) => (
          <option key={doctor.id} value={doctor.id}>
            {doctor.nome}
          </option>
        ))}
      </select>

      <input type="date" value={date} onChange={handleDateChange} />

      {slots.length > 0 && (
        <div>
          <div>Escolhe um horário:</div>
          {slots.map((slot) => (
            <button
              key={slot.id}
              className={selectedSlots?.id === slot.id ? "active" : ""}
              onClick={() => setSelectedSlots(slot)}
            >
              {new Date(slot.inicio).toLocaleTimeString("pt-PT", {
                hour: "2-digit",
                minute: "2-digit",
              })}
            </button>
          ))}
        </div>
      )}

      <button disabled={!selectedSlots} onClick={handleAppointment}>
        Confirmar marcação
      </button>

      {error && <p>{error}</p>}
    </div>
  );
}

export default CreateAppointmentPage;
