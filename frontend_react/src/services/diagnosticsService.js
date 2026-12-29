import axios from "axios";

export async function getDiagnostics(userId) {
  const res = await axios.get(
    `http://localhost:8080/patients/${userId}/diagnostics`,
  );

  return res.data;
}
