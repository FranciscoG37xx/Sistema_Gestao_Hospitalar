import React, { useState } from "react";
import { getLogin } from "../services/loginService";
import { useNavigate } from "react-router-dom";

const LoginPage = () => {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const [error, setError] = useState("");

  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const login = await getLogin(email, password);
      console.log(login);
      localStorage.setItem("login", JSON.stringify(login));
      navigate("/dashboard");
    } catch (err) {
      setError(err.response?.data?.message ?? "Sem ligação ao servidor");
    }
    console.log("Login attempted:", { email, password });
  };

  return (
    <div className="login">
      <h4>Login Page</h4>
      <form onSubmit={handleSubmit}>
        <div className="">
          <label htmlFor="email">Email:</label>
          <input
            type="email"
            id="email"
            name="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />
        </div>
        <div className="text_area">
          <label htmlFor="password">Palavra-passe:</label>
          <input
            type="password"
            id="password"
            name="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
        </div>
        {error && <p>{error}</p>}
        <input type="submit" value="Entrar" className="btn" />
      </form>
    </div>
  );
};

export default LoginPage;
