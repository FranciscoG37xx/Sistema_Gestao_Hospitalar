import axios from "axios";

export async function getDoctors() {
  const res = await axios.get("http://localhost:8080/doctors");

  return res.data;
}
