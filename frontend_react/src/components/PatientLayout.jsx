import { Outlet } from "react-router-dom";
import Sidebar from "./Sidebar";
import Topbar from "./Topbar";

function PatientLayout() {
  return (
    <div className="flex min-h-screen">
      <Sidebar />
      <div className="flex-1 bg-gray-50">
        <Topbar />
        <main>
          <Outlet />
        </main>
      </div>
    </div>
  );
}

export default PatientLayout;
