import type { DashboardSnapshot } from '../types';

interface Props {
  dashboard: DashboardSnapshot;
  connected: boolean;
}

export function StatsBar({ dashboard, connected }: Props) {
  const { stats } = dashboard;
  return (
    <header className="stats-bar">
      <div className="brand">
        <span className="brand-logo">FP</span>
        <div>
          <h1>FlowPay</h1>
          <p>Distribuição e monitoramento de atendimentos</p>
        </div>
      </div>
      <div className="stats">
        <div className="stat">
          <span className="stat-value">{stats.totalActive}</span>
          <span className="stat-label">Em atendimento</span>
        </div>
        <div className="stat stat-warn">
          <span className="stat-value">{stats.totalQueued}</span>
          <span className="stat-label">Na fila</span>
        </div>
        <div className="stat stat-muted">
          <span className="stat-value">{stats.totalCompleted}</span>
          <span className="stat-label">Finalizados</span>
        </div>
      </div>
      <div className={`live-badge ${connected ? 'live-on' : 'live-off'}`}>
        {connected ? 'Tempo real' : 'Reconectando…'}
      </div>
    </header>
  );
}
