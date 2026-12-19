import axios from "axios";

export async function getAppointments(userId) {
  const res = await axios.get(
    `http://localhost:8080/patients/${userId}/appointments`,
  );

  return res.data;
}
