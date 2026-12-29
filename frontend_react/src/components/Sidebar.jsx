import { NavLink, useNavigate } from "react-router-dom";
import {
  House,
  HeartPulse,
  CalendarPlus2,
  Calendar,
  Pill,
  FileText,
  LogOut,
} from "lucide-react";

function Sidebar() {
  const linkClass = ({ isActive }) =>
    `flex items-center gap-3 whitespace-nowrap text-sm rounded-lg px-4 py-2 ${
      isActive ? "bg-teal-50 font-bold text-teal-700" : "text-gray-600"
    }`;

  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem("login");
    navigate("/");
  };

  return (
    <aside className="flex justify-between w-64 shrink-0 flex-col gap-2 border-r border-gray-200 bg-white">
      <div>
        <div className="flex flex-col gap-2 p-6">
          <div className="mb-6 flex items-center gap-3">
            <div className="rounded-lg bg-teal-700 p-2 text-white">
              <HeartPulse size={20} />
            </div>
            <div>
              <div className="font-bold">Smart Hospital</div>
              <div className="text-xs text-gray-500">Portal do Paciente</div>
            </div>
          </div>
          <NavLink to="/dashboard" className={linkClass}>
            <House size={20} className="shrink-0" />
            Início
          </NavLink>
          <NavLink to="/schedule" className={linkClass}>
            <CalendarPlus2 size={20} className="shrink-0" />
            Marcar consulta
          </NavLink>
          <NavLink to="/appointments" className={linkClass}>
            <Calendar size={20} className="shrink-0" />
            As minhas consultas
          </NavLink>
          <NavLink to="/prescriptions" className={linkClass}>
            <Pill size={20} className="shrink-0" />
            Prescrições
          </NavLink>
          <NavLink to="/history" className={linkClass}>
            <FileText size={20} className="shrink-0" />
            Histórico clínico
          </NavLink>
        </div>
      </div>

      <button
        className="flex font-bold items-center text-gray-600 gap-2 p-6"
        onClick={handleLogout}
      >
        <LogOut size={20} />
        Terminar sessão
      </button>
    </aside>
  );
}

export default Sidebar;
