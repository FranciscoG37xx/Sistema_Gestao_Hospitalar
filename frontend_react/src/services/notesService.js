import axios from "axios";

export async function getNotes(userId) {
  const res = await axios.get(`http://localhost:8080/patients/${userId}/notes`);

  return res.data;
}
