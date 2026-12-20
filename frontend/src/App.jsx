import React, { useState } from 'react';
import MinhasConsultasPage from './pages/MinhasConsultasPage';
import MarcarConsultaPage from './pages/MarcarConsultaPage';

export default function App() {
  const [rotaAtual, setRotaAtual] = useState('consultas');
  const [refreshKey, setRefreshKey] = useState(0);
  const [bannerInfo, setBannerInfo] = useState('');

  const handleSessaoExpirada = (mensagem) => {
    setBannerInfo(mensagem || 'A sua sessão expirou. Inicie sessão novamente.');
  };

  const handleNavigate = (rota) => {
    if (rota === 'marcar' || rota === 'consultas') {
      setRotaAtual(rota);
      return;
    }
    setBannerInfo(`Secção "${rota}" ainda não ligada neste módulo.`);
  };

  const handleConsultaMarcada = (consulta) => {
    setRefreshKey((k) => k + 1);
    setBannerInfo(
      `Consulta de ${consulta.especialidade} com ${consulta.medico} marcada para ${consulta.data} às ${consulta.hora}.`
    );
  };

  return (
    <div>
      {bannerInfo && (
        <div
          style={{
            position: 'fixed',
            bottom: 16,
            right: 16,
            backgroundColor: '#0f172a',
            color: '#ffffff',
            padding: '10px 14px',
            borderRadius: 8,
            fontSize: 13,
            zIndex: 60,
            boxShadow: '0 6px 18px rgba(15, 23, 42, 0.25)',
          }}
        >
          <span>{bannerInfo} </span>
          <button
            type="button"
            onClick={() => setBannerInfo('')}
            style={{
              marginLeft: 8,
              background: 'transparent',
              color: '#99f6e4',
              border: 'none',
              cursor: 'pointer',
              fontWeight: 600,
            }}
          >
            Fechar
          </button>
        </div>
      )}

      {rotaAtual === 'marcar' ? (
        <MarcarConsultaPage
          onSessaoExpirada={handleSessaoExpirada}
          onNavigate={handleNavigate}
          onConsultaMarcada={handleConsultaMarcada}
        />
      ) : (
        <MinhasConsultasPage
          refreshKey={refreshKey}
          onSessaoExpirada={handleSessaoExpirada}
          onNavigate={handleNavigate}
        />
      )}
    </div>
  );
}
