import type { CSSProperties } from 'react';
import { completeAttendance } from '../api';
import type { AgentView, Team, TeamQueueView } from '../types';

const TEAM_COLORS: Record<Team, string> = {
  CARDS: '#3b82f6',
  LOANS: '#10b981',
  OTHER: '#a855f7',
};

interface Props {
  queue: TeamQueueView;
  agents: AgentView[];
  onAttendanceChanged?: () => void;
}

export function TeamSection({ queue, agents, onAttendanceChanged }: Props) {
  const color = TEAM_COLORS[queue.team];

  async function handleComplete(id: string) {
    try {
      await completeAttendance(id);
      onAttendanceChanged?.();
    } catch {
      /* dashboard updates via websocket */
    }
  }

  return (
    <section
      className="team-section"
      style={{ '--team-color': color } as CSSProperties}
    >
      <div className="team-header">
        <h2>{queue.teamLabel}</h2>
        <span className="queue-badge">
          Fila: {queue.queueLength}
        </span>
      </div>

      {queue.queued.length > 0 && (
        <div className="queue-block">
          <h3>Aguardando distribuição</h3>
          <ul>
            {queue.queued.map((a) => (
              <li key={a.id}>
                <strong>{a.customerName}</strong>
                <span>{a.subject}</span>
              </li>
            ))}
          </ul>
        </div>
      )}

      <div className="agents-grid">
        {agents.map((agent) => (
          <article key={agent.id} className="agent-card">
            <div className="agent-head">
              <h3>{agent.name}</h3>
              <span className="load">
                {agent.activeCount}/{agent.maxConcurrent}
              </span>
            </div>
            <div className="load-bar">
              <div
                className="load-fill"
                style={{ width: `${(agent.activeCount / agent.maxConcurrent) * 100}%` }}
              />
            </div>
            {agent.attendances.length === 0 ? (
              <p className="agent-empty">Disponível</p>
            ) : (
              <ul className="attendance-list">
                {agent.attendances.map((a) => (
                  <li key={a.id}>
                    <div>
                      <strong>{a.customerName}</strong>
                      <span>{a.subject}</span>
                    </div>
                    <button type="button" onClick={() => handleComplete(a.id)}>
                      Finalizar
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </article>
        ))}
      </div>
    </section>
  );
}
