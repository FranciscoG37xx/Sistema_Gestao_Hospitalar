import axios from "axios";

export async function getAppointments(userId) {
  const res = await axios.get(
    `http://localhost:8080/patients/${userId}/appointments`,
  );

  return res.data;
}

export async function createAppointment(slotId, userId, specialtyId) {
  const res = await axios.post(
    `http://localhost:8080/schedule/${slotId}/${userId}/${specialtyId}`,
  );

  return res.data;
}

export async function cancelAppointment(appointmentId) {
  const res = await axios.put(
    `http://localhost:8080/schedule/${appointmentId}/cancel`,
  );

  return res.data;
}

export async function rescheduleAppointment(appointmentId, slotId) {
  const res = await axios.put(
    `http://localhost:8080/schedule/${appointmentId}/reschedule/${slotId}`,
  );

  return res.data;
}
