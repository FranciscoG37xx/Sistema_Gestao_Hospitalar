import axios from "axios";

export async function getPrescriptions(userId) {
  const res = await axios.get(
    `http://localhost:8080/patients/prescriptions/${userId}`,
  );

  return res.data;
}
