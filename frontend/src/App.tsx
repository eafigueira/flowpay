import { useState } from 'react';
import { AttendanceHistory } from './components/AttendanceHistory';
import { NewAttendanceForm } from './components/NewAttendanceForm';
import { StatsBar } from './components/StatsBar';
import { TeamSection } from './components/TeamSection';
import { useDashboard } from './hooks/useDashboard';
import type { Team } from './types';
import './App.css';

const TEAM_ORDER: Team[] = ['CARDS', 'LOANS', 'OTHER'];

export default function App() {
  const { dashboard, connected, error, refresh } = useDashboard();
  const [historyVersion, setHistoryVersion] = useState(0);
  const [resetHistoryToFirstPage, setResetHistoryToFirstPage] = useState(false);

  /** Informa o histórico que a lista na API mudou (criar/finalizar). */
  function bumpHistoryVersion(resetToFirstPage = false) {
    setResetHistoryToFirstPage(resetToFirstPage);
    setHistoryVersion((v) => v + 1);
  }

  function handleAttendanceCreated() {
    refresh();
    bumpHistoryVersion(true);
  }

  function handleAttendanceChanged() {
    bumpHistoryVersion(false);
  }

  if (!dashboard) {
    return (
      <div className="app loading">
        <p>Conectando ao monitoramento em tempo real…</p>
      </div>
    );
  }

  return (
    <div className="app">
      <StatsBar dashboard={dashboard} connected={connected} />
      {error && <p className="banner-error">{error}</p>}

      <main className="layout">
        <NewAttendanceForm onCreated={handleAttendanceCreated} />

        <div className="teams">
          {TEAM_ORDER.map((team) => {
            const queue = dashboard.queues.find((q) => q.team === team)!;
            const agents = dashboard.agents.filter((a) => a.team === team);
            return (
              <TeamSection
                key={team}
                queue={queue}
                agents={agents}
                onAttendanceChanged={handleAttendanceChanged}
              />
            );
          })}
        </div>

        {dashboard.recentCompleted.length > 0 && (
          <section className="panel recent-panel">
            <h2>Últimos finalizados</h2>
            <ul className="recent-list">
              {dashboard.recentCompleted.map((a) => (
                <li key={a.id}>
                  <strong>{a.customerName}</strong>
                  <span>{a.subject}</span>
                  <time>
                    {a.completedAt
                      ? new Date(a.completedAt).toLocaleTimeString('pt-BR')
                      : '—'}
                  </time>
                </li>
              ))}
            </ul>
          </section>
        )}

        <AttendanceHistory
          historyVersion={historyVersion}
          resetToFirstPage={resetHistoryToFirstPage}
        />
      </main>
    </div>
  );
}
