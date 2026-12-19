import axios from "axios";

export async function getSpecialties() {
  const res = await axios.get("http://localhost:8080/specialties");

  return res.data;
}
