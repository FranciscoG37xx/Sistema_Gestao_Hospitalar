import { useState } from "react";
import { getLogin } from "../services/loginService";
import { useNavigate } from "react-router-dom";
import {
  HeartPulse,
  Sparkle,
  CalendarPlus2,
  Pill,
  FileText,
  Mail,
  Lock,
  Eye,
  EyeOff,
  ArrowRight,
  TriangleAlert,
} from "lucide-react";

const LoginPage = () => {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [wrongData, setWrongData] = useState(false);

  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setWrongData(false);

    try {
      const login = await getLogin(email, password);
      localStorage.setItem("login", JSON.stringify(login));
      navigate("/dashboard");
    } catch (err) {
      if (err.response?.status === 409) {
        setWrongData(true);
        setError(
          "O email ou a palavra-passe estão incorretos. Verifique os dados e tente novamente.",
        );
      } else {
        setError("Sem ligação ao servidor. Tente novamente mais tarde.");
      }
    }
  };

  const inputClass = `w-full rounded-lg border py-3 pl-12 outline-none focus:ring-2 ${
    wrongData
      ? "border-red-600 focus:ring-red-100"
      : "border-gray-300 focus:border-teal-700 focus:ring-teal-100"
  }`;

  return (
    <div className="flex min-h-screen bg-white p-4">
      <div className="relative hidden w-5/12 flex-col justify-between overflow-hidden rounded-3xl bg-linear-to-br from-[#0B4A46] to-teal-700 p-13 text-white lg:flex">
        <div className="absolute -top-33 -right-44 h-117 w-117 rounded-full bg-white/8"></div>
        <div className="absolute -bottom-26 -left-33 h-117 w-117 rounded-full bg-white/6"></div>
        <div className="absolute right-0 bottom-24 h-61 w-61 rounded-full bg-white/8"></div>

        <div className="relative flex items-center gap-3">
          <div className="rounded-lg bg-white/15 p-2.5">
            <HeartPulse size={22} />
          </div>
          <div>
            <div className="text-lg leading-6 font-semibold">
              Smart Hospital
            </div>
            <div className="text-sm text-white/70">Hospital digital</div>
          </div>
        </div>

        <div className="relative my-10">
          <div className="flex w-fit items-center gap-2 rounded-full bg-white/15 px-3 py-1.5 text-sm font-medium">
            <Sparkle size={16} />
            Portal do Paciente
          </div>
          <h2 className="mt-6 max-w-md text-4xl leading-tight font-bold tracking-tight xl:text-[2.75rem]">
            Os seus cuidados de saúde, num só lugar.
          </h2>
          <p className="mt-4 max-w-lg text-lg text-white/70">
            Marque consultas, consulte prescrições e acompanhe o seu histórico
            clínico, a qualquer hora.
          </p>

          <div className="mt-10 flex flex-col gap-4">
            <div className="flex items-center gap-4">
              <div className="rounded-lg bg-white/15 p-2.5">
                <CalendarPlus2 size={20} />
              </div>
              Marque consultas em poucos cliques
            </div>
            <div className="flex items-center gap-4">
              <div className="rounded-lg bg-white/15 p-2.5">
                <Pill size={20} />
              </div>
              Peça a renovação de prescrições
            </div>
            <div className="flex items-center gap-4">
              <div className="rounded-lg bg-white/15 p-2.5">
                <FileText size={20} />
              </div>
              Consulte todo o seu histórico clínico
            </div>
          </div>
        </div>

        <div className="relative text-sm text-white/70">
          © 2026 Smart Hospital · Política de Privacidade · Ajuda
        </div>
      </div>

      <div className="flex flex-1 items-center justify-center px-4 py-8">
        <div className="w-full max-w-117">
          <h1 className="text-3xl font-bold tracking-tight text-gray-900">
            Iniciar sessão
          </h1>
          <p className="mt-2 text-gray-500">
            Bem-vindo de volta. Introduza os seus dados para continuar.
          </p>

          {error && (
            <div
              role="alert"
              className="mt-5 flex gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-red-700"
            >
              <TriangleAlert size={22} className="shrink-0" />
              <div>
                <div className="font-semibold">
                  Não foi possível iniciar sessão
                </div>
                <p className="text-sm leading-relaxed">{error}</p>
              </div>
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-6">
            <label htmlFor="email" className="text-sm font-medium">
              Email
            </label>
            <div className="relative mt-2">
              <Mail
                size={20}
                className="absolute top-1/2 left-4 -translate-y-1/2 text-gray-400"
              />
              <input
                type="email"
                id="email"
                name="email"
                autoComplete="email"
                className={`${inputClass} pr-4`}
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>

            <label htmlFor="password" className="mt-6 block text-sm font-medium">
              Palavra-passe
            </label>
            <div className="relative mt-2">
              <Lock
                size={20}
                className="absolute top-1/2 left-4 -translate-y-1/2 text-gray-400"
              />
              <input
                type={showPassword ? "text" : "password"}
                id="password"
                name="password"
                autoComplete="current-password"
                className={`${inputClass} pr-12 [&::-ms-reveal]:hidden`}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
              <button
                type="button"
                aria-label={
                  showPassword
                    ? "Esconder palavra-passe"
                    : "Mostrar palavra-passe"
                }
                className="absolute top-1/2 right-4 -translate-y-1/2 cursor-pointer text-gray-500"
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
              </button>
            </div>

            <button
              type="button"
              className="mt-2 ml-auto block cursor-pointer text-sm font-medium text-teal-700"
            >
              Esqueci-me da palavra-passe
            </button>

            <button
              type="submit"
              className="mt-5 flex w-full cursor-pointer items-center justify-center gap-2 rounded-lg bg-teal-700 py-3 font-semibold text-white hover:bg-teal-800"
            >
              <ArrowRight size={20} />
              Entrar
            </button>
          </form>

          <div className="my-5 flex items-center gap-3 text-sm text-gray-400">
            <div className="h-px flex-1 bg-gray-200"></div>
            ou
            <div className="h-px flex-1 bg-gray-200"></div>
          </div>

          <button
            type="button"
            className="w-full cursor-pointer rounded-lg border border-gray-300 py-3 font-semibold shadow-sm hover:bg-gray-50"
          >
            Continuar com Google
          </button>

          <p className="mt-6 text-center text-sm text-gray-500">
            Ainda não tem conta?{" "}
            <button
              type="button"
              className="cursor-pointer font-medium text-teal-700"
            >
              Criar conta
            </button>
          </p>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
