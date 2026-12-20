import { Search } from "lucide-react";

function Topbar() {
  const user = JSON.parse(localStorage.getItem("login"));

  return (
    <header className="flex items-center justify-between border-b border-gray-200 bg-white px-8 py-4">
      <form class="w-full max-w-md">
        <div className="relative">
          <div className="absolute inset-y-0 start-0 flex items-center ps-3 pointer-events-none text-gray-400 ">
            <Search size={20} />
          </div>
          <input
            type="search"
            id="search"
            class="block w-full rounded-lg border border-gray-300 p-3 ps-9 pl-11 text-sm placeholder:text-gray-400"
            placeholder="Pesquisar consultas, médicos, prescrições..."
            required
          />
        </div>
      </form>
      <div className="flex items-center gap-4">
        <div className="border-1 h-10 text-gray-300"></div>
        <div className="flex flex-col">
          <span className="font-semibold">{user.nome}</span>
          <span className="text-gray-400">
            {user.perfil.charAt(0).toUpperCase() +
              user.perfil.slice(1).toLowerCase()}
          </span>
        </div>
      </div>
    </header>
  );
}

export default Topbar;
