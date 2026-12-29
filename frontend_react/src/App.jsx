import { useState } from "react";
import heroImg from "./assets/hero.png";
import reactLogo from "./assets/react.svg";
import viteLogo from "./assets/vite.svg";
import LoginPage from "./pages/LoginPage";
import { BrowserRouter, Routes, Route } from "react-router-dom";
import DashboardPage from "./pages/DashboardPage";
import CreateAppointmentPage from "./pages/CreateAppointmentPage";
import AppointmentsPage from "./pages/AppointmentsPage";
import PrescriptionsPage from "./pages/PrescriptionsPage";
import HistoryPage from "./pages/HistoryPage";
import PatientsOnly from "./components/PatientsOnly";
import PatientLayout from "./components/PatientLayout";
import AlreadyLogged from "./components/AlreadyLogged";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route
          path="/"
          element={
            <AlreadyLogged>
              <LoginPage />
            </AlreadyLogged>
          }
        />
        <Route
          element={
            <PatientsOnly>
              <PatientLayout />
            </PatientsOnly>
          }
        >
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

          <Route
            path="/prescriptions"
            element={
              <PatientsOnly>
                <PrescriptionsPage />
              </PatientsOnly>
            }
          />

          <Route
            path="/history"
            element={
              <PatientsOnly>
                <HistoryPage />
              </PatientsOnly>
            }
          />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
