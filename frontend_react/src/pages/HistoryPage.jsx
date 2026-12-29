import { useState, useEffect } from "react";
import { getAppointments } from "../services/appointmentsService";
import { getNotes } from "../services/notesService";
import { getDiagnostics } from "../services/diagnosticsService";
import { format } from "date-fns";
import { pt } from "date-fns/locale";
import {
  Activity,
  Calendar,
  ChevronDown,
  Download,
  FileText,
  Funnel,
  Stethoscope,
} from "lucide-react";
import { jsPDF } from "jspdf";

function HistoryPage() {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [type, setType] = useState("");
  const [from, setFrom] = useState("");
  const [to, setTo] = useState("");
  const [filters, setFilters] = useState({ type: "", from: "", to: "" });

  const user = JSON.parse(localStorage.getItem("login"));

  useEffect(() => {
    const getHistory = async () => {
      try {
        const appointments = await getAppointments(user.id);
        const notes = await getNotes(user.id);
        const diagnostics = await getDiagnostics(user.id);
        const now = new Date();

        const pastAppointments = appointments
          .filter(
            (app) =>
              new Date(app.horarioConsulta) <= now &&
              app.estado !== "CANCELADA" &&
              app.estado !== "FALTOU",
          )
          .map((app) => ({
            id: `consulta-${app.id}`,
            type: "Consulta",
            title: `Consulta de ${app.especialidade}`,
            description: `Dr. ${app.medico}`,
            date: app.horarioConsulta,
          }));

        const clinicalNotes = notes.map((note) => ({
          id: `nota-${note.id}`,
          type: "Nota clínica",
          title: "Nota clínica",
          description: `Dr. ${note.medico} · ${note.texto}`,
          date: note.criadaEm,
        }));

        const clinicalDiagnostics = diagnostics.map((diagnostic) => ({
          id: `diagnostico-${diagnostic.id}`,
          type: "Diagnóstico",
          title: "Diagnóstico registado",
          description: `${diagnostic.descricao} (${diagnostic.codigoCID})`,
          date: diagnostic.data,
        }));

        setHistory(
          [...pastAppointments, ...clinicalNotes, ...clinicalDiagnostics].sort(
            (a, b) => new Date(b.date) - new Date(a.date),
          ),
        );
      } catch (err) {
        setError(err.response?.data?.message ?? "Sem ligação ao servidor");
      } finally {
        setLoading(false);
      }
    };

    getHistory();
  }, [user.id]);

  const visible = history.filter((item) => {
    const day = format(new Date(item.date), "yyyy-MM-dd");

    return (
      (!filters.type || item.type === filters.type) &&
      (!filters.from || day >= filters.from) &&
      (!filters.to || day <= filters.to)
    );
  });

  const styles = {
    Consulta: {
      icon: <Stethoscope size={22} />,
      iconClass: "bg-teal-50 text-teal-700",
      badgeClass: "bg-emerald-50 text-emerald-600",
    },
    "Nota clínica": {
      icon: <FileText size={22} />,
      iconClass: "bg-blue-50 text-blue-700",
      badgeClass: "bg-blue-50 text-blue-700",
    },
    Diagnóstico: {
      icon: <Activity size={22} />,
      iconClass: "bg-orange-50 text-orange-700",
      badgeClass: "bg-orange-50 text-orange-700",
    },
  };

  const getMonth = (item) =>
    format(new Date(item.date), "MMMM yyyy", { locale: pt });

  const handleSubmit = (e) => {
    e.preventDefault();
    setFilters({ type, from, to });
  };

  const handleDownload = () => {
    const doc = new jsPDF();

    doc.setFillColor(15, 118, 110);
    doc.rect(0, 0, 210, 30, "F");
    doc.setTextColor(255, 255, 255);
    doc.setFontSize(20);
    doc.text("Smart Hospital", 20, 19);

    doc.setTextColor(0, 0, 0);
    doc.setFontSize(16);
    doc.text("Histórico clínico", 20, 48);
    doc.setFontSize(12);
    doc.text(`Paciente: ${user.nome}`, 20, 58);
    doc.line(20, 64, 190, 64);

    let y = 76;

    visible.forEach((item) => {
      doc.setFontSize(12);
      const lines = doc.splitTextToSize(item.description, 170);

      if (y + 14 > 280) {
        doc.addPage();
        y = 20;
      }

      doc.setFontSize(14);
      doc.text(item.title, 20, y);
      doc.setFontSize(12);
      doc.text(
        format(new Date(item.date), "d MMM yyyy", { locale: pt }),
        190,
        y,
        { align: "right" },
      );
      y += 7;

      lines.forEach((line) => {
        if (y > 280) {
          doc.addPage();
          y = 20;
        }
        doc.text(line, 20, y);
        y += 6;
      });

      y += 8;
    });

    doc.save("historico-clinico.pdf");
  };

  return (
    <div className="m-12">
      <div className="mb-6 flex flex-row items-center justify-between">
        <div>
          <div className="text-2xl font-bold mb-1">Histórico clínico</div>
          <div className="text-gray-500">
            Consultas, diagnósticos e notas clínicas registados no seu processo.
          </div>
        </div>
        <button
          disabled={visible.length === 0}
          className={`font-medium flex flex-row items-center bg-white border border-gray-300 py-2.5 px-5 rounded-lg gap-2 ${
            visible.length === 0
              ? "cursor-not-allowed opacity-50"
              : "cursor-pointer"
          }`}
          onClick={handleDownload}
        >
          <Download size={20} />
          Descarregar PDF
        </button>
      </div>

      {error && <p className="mb-4 text-red-600">{error}</p>}

      <form
        onSubmit={handleSubmit}
        className="mb-6 flex items-end gap-4 rounded-2xl border border-gray-200 bg-white p-6 shadow-sm"
      >
        <div className="flex-1">
          <label htmlFor="type" className="text-sm font-medium">
            Tipo
          </label>
          <div className="relative mt-2">
            <Funnel
              size={18}
              className="pointer-events-none absolute top-1/2 left-4 -translate-y-1/2 text-gray-400"
            />
            <select
              id="type"
              className="h-12 w-full cursor-pointer appearance-none rounded-lg border border-gray-300 bg-white px-11"
              value={type}
              onChange={(e) => setType(e.target.value)}
            >
              <option value="">Todos os tipos</option>
              <option value="Consulta">Consultas</option>
              <option value="Diagnóstico">Diagnósticos</option>
              <option value="Nota clínica">Notas clínicas</option>
            </select>
            <ChevronDown
              size={18}
              className="pointer-events-none absolute top-1/2 right-4 -translate-y-1/2"
            />
          </div>
        </div>
        <div className="flex-1">
          <label htmlFor="from" className="text-sm font-medium">
            De
          </label>
          <input
            type="date"
            id="from"
            className="mt-2 h-12 w-full rounded-lg border border-gray-300 px-4"
            value={from}
            max={to}
            onChange={(e) => setFrom(e.target.value)}
          />
        </div>
        <div className="flex-1">
          <label htmlFor="to" className="text-sm font-medium">
            Até
          </label>
          <input
            type="date"
            id="to"
            className="mt-2 h-12 w-full rounded-lg border border-gray-300 px-4"
            value={to}
            min={from}
            onChange={(e) => setTo(e.target.value)}
          />
        </div>
        <button
          type="submit"
          className="h-12 cursor-pointer rounded-lg bg-teal-700 px-5 font-semibold text-white"
        >
          Aplicar filtros
        </button>
      </form>

      {!loading && !error && visible.length === 0 && (
        <p>Sem registos no histórico</p>
      )}

      {visible.length > 0 && (
        <div className="rounded-2xl border border-gray-200 bg-white p-8 shadow-sm">
          {visible.map((item, index) => (
            <div key={item.id}>
              {(index === 0 ||
                getMonth(item) !== getMonth(visible[index - 1])) && (
                <div className="mb-4 text-xs font-semibold tracking-wider text-gray-400 uppercase">
                  {getMonth(item)}
                </div>
              )}
              <div className="flex gap-4">
                <div className="flex flex-col items-center">
                  <div
                    className={`rounded-lg p-2.5 ${styles[item.type].iconClass}`}
                  >
                    {styles[item.type].icon}
                  </div>
                  <div className="my-2 w-0.5 flex-1 bg-gray-200"></div>
                </div>
                <div className="min-w-0 flex-1 pb-8">
                  <div className="font-semibold">{item.title}</div>
                  <div className="mt-1 text-sm wrap-break-word text-gray-500">
                    {item.description}
                  </div>
                  <div className="mt-1 flex items-center gap-2 text-sm text-gray-400">
                    <Calendar size={15} />
                    {format(new Date(item.date), "d MMM yyyy", { locale: pt })}
                  </div>
                </div>
                <div
                  className={`flex shrink-0 items-center gap-2 self-start rounded-2xl px-3 py-0.5 text-xs font-bold ${styles[item.type].badgeClass}`}
                >
                  <span className="h-1.5 w-1.5 rounded-full bg-current"></span>
                  {item.type}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default HistoryPage;
