import React, { useState, useEffect } from "react";
import { getPrescriptions } from "../services/prescriptionsService";
import { format, differenceInCalendarDays } from "date-fns";
import { pt } from "date-fns/locale";
import { Pill, Download, RefreshCw, ArrowRight } from "lucide-react";
import { jsPDF } from "jspdf";

function PrescriptionsPage() {
  const [prescriptions, setPrescriptions] = useState([]);
  const [selectedPrescription, setSelectedPrescription] = useState(null);
  const [prescriptionToRenew, setPrescriptionToRenew] = useState(null);

  const [tab, setTab] = useState("ativas");

  const [error, setError] = useState("");
  const [renewError, setRenewError] = useState("");

  const user = JSON.parse(localStorage.getItem("login"));

  const now = new Date();
  const getDays = (p) => differenceInCalendarDays(new Date(p.validade), now);

  const ativas = prescriptions.filter(
    (p) => getDays(p) >= 0 && p.estado !== "ANULADA",
  );
  const expiradas = prescriptions.filter(
    (p) => getDays(p) < 0 || p.estado === "ANULADA",
  );
  const visible = tab === "ativas" ? ativas : expiradas;

  useEffect(() => {
    getPrescriptions(user.id)
      .then((data) =>
        setPrescriptions(data.filter((p) => p.estado !== "RASCUNHO")),
      )
      .catch((err) =>
        setError(err.response?.data?.message ?? "Sem ligação ao servidor"),
      );
  }, []);

  const handleTabChange = (value) => {
    setTab(value);
    setSelectedPrescription(null);
  };

  const handleRenew = () => {
    setRenewError("O pedido de renovação ainda não está disponível.");
  };

  const handleDownload = (list) => {
    const doc = new jsPDF();

    list.forEach((p, index) => {
      if (index > 0) doc.addPage();

      doc.setFillColor(15, 118, 110);
      doc.rect(0, 0, 210, 30, "F");
      doc.setTextColor(255, 255, 255);
      doc.setFontSize(20);
      doc.text("Smart Hospital", 20, 19);

      doc.setTextColor(0, 0, 0);
      doc.setFontSize(16);
      doc.text(`Prescrição nº ${p.id}`, 20, 48);

      doc.setFontSize(12);
      doc.text(`Paciente: ${user.nome}`, 20, 62);
      doc.text(`Médico: ${p.medico ? `Dr. ${p.medico}` : "-"}`, 20, 70);
      doc.text(
        `Válida até: ${format(new Date(p.validade), "d 'de' MMMM 'de' yyyy", { locale: pt })}`,
        20,
        78,
      );
      doc.line(20, 86, 190, 86);

      p.linhaPrescricaoDTO.forEach((line, i) => {
        const y = 100 + i * 28;
        doc.setFontSize(14);
        doc.text(`${line.nomeMedicamento} ${line.dosagemMedicamento}`, 20, y);
        doc.setFontSize(12);
        doc.text(`Dose: ${line.dose} mg`, 20, y + 8);
        doc.text(
          `${line.posologia}, durante ${line.duracaoDias} dias`,
          20,
          y + 15,
        );
      });
    });

    doc.save("prescricoes.pdf");
  };

  const getEstado = (p) => {
    if (p.estado === "ANULADA") return "Anulada";
    if (getDays(p) < 0) return "Expirada";
    if (!p.renovavel) return "Não renovável";
    if (getDays(p) === 0) return "Termina hoje";
    if (getDays(p) === 1) return "Termina amanhã";
    if (getDays(p) <= 7) return `Termina em ${getDays(p)} dias`;
    return "Renovável";
  };

  return (
    <div className="m-12">
      <div className="mb-6 flex flex-row items-center justify-between">
        <div>
          <div className="text-2xl font-bold mb-1">As minhas prescrições</div>
          <div className="text-gray-500">
            Consulte a medicação ativa e peça renovações ao seu médico.
          </div>
        </div>
        <button
          disabled={visible.length === 0}
          className={`font-medium flex flex-row items-center bg-white border border-gray-300 py-2.5 px-5 rounded-lg gap-2 ${
            visible.length === 0
              ? "cursor-not-allowed opacity-50"
              : "cursor-pointer"
          }`}
          onClick={() => handleDownload(visible)}
        >
          <Download size={20} />
          Descarregar todas
        </button>
      </div>
      {error && <p className="mb-4 text-red-600">{error}</p>}
      <div className="mb-6 flex w-fit gap-1 rounded-lg bg-gray-100 p-1">
        <button
          onClick={() => handleTabChange("ativas")}
          className={`cursor-pointer rounded-md px-4 py-2 text-sm ${
            tab === "ativas"
              ? "bg-white font-semibold shadow-sm"
              : "text-gray-500"
          }`}
        >
          Ativas ({ativas.length})
        </button>
        <button
          onClick={() => handleTabChange("expiradas")}
          className={`cursor-pointer rounded-md px-4 py-2 text-sm ${
            tab === "expiradas"
              ? "bg-white font-semibold shadow-sm"
              : "text-gray-500"
          }`}
        >
          Expiradas
        </button>
      </div>
      {visible.length === 0 && !error && <p>Sem prescrições</p>}
      {visible.length > 0 && (
        <div className="overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-sm">
          <table className="w-full text-left">
            <thead className="bg-gray-50 text-xs uppercase text-gray-500">
              <tr>
                <th className="px-6 py-3">Medicamento</th>
                <th className="px-6 py-3">Posologia</th>
                <th className="px-6 py-3">Médico</th>
                <th className="px-6 py-3">Válida até</th>
                <th className="px-6 py-3">Renovação</th>
                <th className="px-6 py-3"></th>
              </tr>
            </thead>
            <tbody>
              {visible.map((p) => (
                <tr
                  key={p.id}
                  className="border-t border-gray-200 cursor-pointer"
                  onClick={() => setSelectedPrescription(p)}
                >
                  <td className="px-6 py-4">
                    {p.linhaPrescricaoDTO.map((line) => (
                      <div
                        key={line.id}
                        className="flex flex-row items-center gap-3"
                      >
                        <Pill
                          className="bg-teal-50 text-teal-700 p-2 rounded-lg shrink-0"
                          size={35}
                        />
                        <div>
                          <div className="font-bold">
                            {line.nomeMedicamento} {line.dosagemMedicamento}
                          </div>
                          <div className="text-sm text-gray-500">
                            {line.dose} mg
                          </div>
                        </div>
                      </div>
                    ))}
                  </td>
                  <td className="px-6 py-4">
                    {p.linhaPrescricaoDTO.map((line) => (
                      <div key={line.id}>{line.posologia}</div>
                    ))}
                  </td>
                  <td className="px-6 py-4">
                    {p.medico ? `Dr. ${p.medico}` : "-"}
                  </td>
                  <td className="px-6 py-4">
                    {format(new Date(p.validade), "d MMM", { locale: pt })}
                  </td>
                  <td className="px-6 py-4">
                    <div
                      className={`flex w-fit items-center gap-2 rounded-2xl px-3 py-0.5 text-xs font-bold ${
                        getEstado(p) === "Renovável"
                          ? "bg-emerald-50 text-emerald-600"
                          : getEstado(p).startsWith("Termina")
                            ? "bg-orange-50 text-orange-700"
                            : "bg-gray-100 text-gray-500"
                      }`}
                    >
                      <span className="h-1.5 w-1.5 rounded-full bg-current"></span>
                      {getEstado(p)}
                    </div>
                  </td>
                  <td className="px-6 py-4">
                    <div className="flex justify-end gap-4">
                      {tab === "ativas" && p.renovavel && (
                        <button
                          className="flex flex-row items-center gap-2 cursor-pointer rounded-lg bg-teal-50 px-3 py-1.5 text-sm font-semibold text-teal-700"
                          onClick={() => {
                            setRenewError("");
                            setPrescriptionToRenew(p);
                          }}
                        >
                          <RefreshCw size={15} />
                          Pedir renovação
                        </button>
                      )}
                      <button
                        className="cursor-pointer rounded-lg border border-gray-300 p-2"
                        onClick={() => handleDownload([p])}
                      >
                        <Download size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      {selectedPrescription && (
        <div className="mt-6 bg-white rounded-2xl border border-gray-200 p-6 shadow-sm">
          <div className="font-bold mb-4">Detalhe da prescrição</div>
          {selectedPrescription.linhaPrescricaoDTO.map((line) => (
            <div key={line.id} className="grid grid-cols-4 gap-4">
              <div className="bg-gray-100 rounded-lg p-4">
                <div className="text-sm text-gray-500">Medicamento</div>
                <div className="font-semibold">
                  {line.nomeMedicamento} {line.dosagemMedicamento}
                </div>
              </div>
              <div className="bg-gray-100 rounded-lg p-4">
                <div className="text-sm text-gray-500">Posologia</div>
                <div className="font-semibold">
                  {line.dose} mg, {line.posologia}
                </div>
              </div>
              <div className="bg-gray-100 rounded-lg p-4">
                <div className="text-sm text-gray-500">Prescrita por</div>
                <div className="font-semibold">
                  {selectedPrescription.medico
                    ? `Dr. ${selectedPrescription.medico}`
                    : "-"}
                </div>
              </div>
              <div className="bg-gray-100 rounded-lg p-4">
                <div className="text-sm text-gray-500">Validade</div>
                <div className="font-semibold">
                  Até{" "}
                  {format(
                    new Date(selectedPrescription.validade),
                    "d MMM yyyy",
                    {
                      locale: pt,
                    },
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
      {prescriptionToRenew && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="w-full max-w-md rounded-2xl bg-white p-7 shadow-lg">
            <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-teal-50 text-teal-700">
              <RefreshCw size={24} />
            </div>

            <h2 className="mt-5 text-xl font-bold">
              Pedir renovação de{" "}
              {prescriptionToRenew.linhaPrescricaoDTO
                .map((line) => line.nomeMedicamento)
                .join(", ")}
              ?
            </h2>

            <p className="mt-2 text-sm leading-relaxed text-gray-500">
              O pedido será enviado ao seu médico. Receberá a resposta por
              email.
            </p>

            {renewError && (
              <p className="mt-4 text-sm text-red-600">{renewError}</p>
            )}

            <div className="mt-6 flex gap-3">
              <button
                className="flex-1 cursor-pointer rounded-lg border-2 border-gray-300 py-3 text-sm font-semibold"
                onClick={() => setPrescriptionToRenew(null)}
              >
                Voltar
              </button>
              <button
                className="flex-1 flex items-center justify-center gap-2 cursor-pointer rounded-lg bg-teal-700 py-3 text-sm font-semibold text-white"
                onClick={handleRenew}
              >
                <ArrowRight size={16} />
                Enviar pedido
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default PrescriptionsPage;
