import axios from "axios";

export async function getSlots(doctorId, date) {
  const res = await axios.get(
    `http://localhost:8080/slots/doctor/${doctorId}/${date}`,
  );

  return res.data;
}
