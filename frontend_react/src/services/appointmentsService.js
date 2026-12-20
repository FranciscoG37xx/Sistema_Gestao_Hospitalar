import axios from "axios";

export async function getAppointments(userId) {
  const res = await axios.get(
    `http://localhost:8080/patients/${userId}/appointments`,
  );

  return res.data;
}

export async function createAppointment(slotId, userId) {
  const res = await axios.post(
    `http://localhost:8080/schedule/${slotId}/${userId}`,
  );

  return res.data;
}
