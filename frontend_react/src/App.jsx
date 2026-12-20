import { useState } from "react";
import heroImg from "./assets/hero.png";
import reactLogo from "./assets/react.svg";
import viteLogo from "./assets/vite.svg";
import LoginPage from "./pages/LoginPage";
import "./App.css";
import { BrowserRouter, Routes, Route } from "react-router-dom";
import DashboardPage from "./pages/DashboardPage";
import CreateAppointmentPage from "./pages/CreateAppointmentPage";
import AppointmentsPage from "./pages/AppointmentsPage";
import PatientsOnly from "./components/PatientsOnly";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<LoginPage />} />
        <Route
          path="/dashboard"
          element={
            <PatientsOnly>
              <DashboardPage />
            </PatientsOnly>
          }
        />
        <Route
          path="/schedule"
          element={
            <PatientsOnly>
              <CreateAppointmentPage />
            </PatientsOnly>
          }
        />
        <Route
          path="/schedule/:appointmentId"
          element={
            <PatientsOnly>
              <CreateAppointmentPage />
            </PatientsOnly>
          }
        />
        <Route
          path="/appointments"
          element={
            <PatientsOnly>
              <AppointmentsPage />
            </PatientsOnly>
          }
        />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
