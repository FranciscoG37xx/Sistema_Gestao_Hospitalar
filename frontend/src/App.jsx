
import AgendarConsultaPage from './pages/AgendarConsultaPage';
import './styles/agendamento.css';

export default function App() {
    return (
        <div className="portal-layout">
            <aside className="portal-sidebar">
                <div>
                    <div className="brand-box">
                        <div className="brand-logo">♡</div>

                        <div>
                            <strong>Smart Hospital</strong>
                            <span>Portal do Paciente</span>
                        </div>
                    </div>

                    <nav className="sidebar-menu" aria-label="Menu principal">
                        <span className="menu-title">MENU</span>

                        <a
                            href="#inicio"
                            onClick={(e) => e.preventDefault()}
                        >
                            <span>⌂</span>
                            Início
                        </a>

                        <a
                            href="#marcar"
                            className="active"
                            aria-current="page"
                            onClick={(e) => e.preventDefault()}
                        >
                            <span>▦</span>
                            Marcar consulta
                        </a>

                        <a
                            href="#consultas"
                            onClick={(e) => e.preventDefault()}
                        >
                            <span>▣</span>
                            As minhas consultas
                        </a>

                        <a
                            href="#prescricoes"
                            onClick={(e) => e.preventDefault()}
                        >
                            <span>♧</span>
                            Prescrições
                        </a>

                        <a
                            href="#historico"
                            onClick={(e) => e.preventDefault()}
                        >
                            <span>▤</span>
                            Histórico clínico
                        </a>

                        <a
                            href="#notificacoes"
                            onClick={(e) => e.preventDefault()}
                        >
                            <span>♧</span>
                            Notificações
                            <span className="notification-count">3</span>
                        </a>

                        <a
                            href="#dados"
                            onClick={(e) => e.preventDefault()}
                        >
                            <span>♙</span>
                            Dados pessoais
                        </a>
                    </nav>
                </div>

                <div className="sessao-card">
                    <strong>♢ Sessão segura</strong>

                    <p>
                        Termina automaticamente após 15 min sem atividade.
                    </p>

                    <button
                        type="button"
                        className="btn-logout"
                    >
                        → Terminar sessão
                    </button>
                </div>
            </aside>

            <div className="portal-main">
                <header className="portal-topbar">
                    <input
                        type="search"
                        className="topbar-search"
                        placeholder="Pesquisar consultas, médicos, prescrições..."
                        aria-label="Pesquisar"
                    />

                    <div className="topbar-actions">
                        <span className="sessao-pill">
                            • Sessão ativa · 15 min
                        </span>

                        <div className="user-chip">
                            <span className="avatar-initials">
                                AM
                            </span>

                            <div>
                                <strong>Ana Martins</strong>
                                <small>Paciente</small>
                            </div>
                        </div>
                    </div>
                </header>

                <main className="portal-content">
                    <AgendarConsultaPage />
                </main>
            </div>
        </div>
    );
}
