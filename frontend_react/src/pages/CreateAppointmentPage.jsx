import React, { useState, useEffect } from "react";
import { getSpecialties } from "../services/specialtiesService";
import { getDoctors } from "../services/doctorsService";

function CreateAppointmentPage() {
  const [specialties, setSpecialties] = useState([]);
  const [selectedSpecialty, setSelectedSpecialty] = useState("");

  const [doctors, setDoctors] = useState([]);
  const [selectedDoctors, setSelectedDoctors] = useState([]);

  const filteredDoctors = doctors.filter((d) =>
    d.especialidades.includes(selectedSpecialty),
  );

  useEffect(() => {
    getSpecialties().then((data) => setSpecialties(data));
    getDoctors().then((data) => setDoctors(data));
  }, []);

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
      <select
        value={selectedSpecialty}
        onChange={(e) => setSelectedSpecialty(e.target.value)}
      >
        {specialties.map((specialty) => (
          <option key={specialty.id} value={specialty.nome}>
            {specialty.nome}
          </option>
        ))}
      </select>
      <div>Médico:</div>
      <select value={doctors} onChange={(e) => setDoctors(e.target.value)}>
        {filteredDoctors.map((doctor) => (
          <option key={doctor.id} value={doctor.nome}>
            {doctor.nome}
          </option>
        ))}
      </select>
    </div>
  );
}

export default CreateAppointmentPage;
