import { useCallback, useEffect, useState } from 'react';
import { fetchAttendances } from '../api';
import type { Attendance, AttendanceStatus, Page, Team } from '../types';

const PAGE_SIZE = 10;

const TEAM_LABELS: Record<Team, string> = {
  CARDS: 'Cartões',
  LOANS: 'Empréstimos',
  OTHER: 'Outros',
};

const STATUS_LABELS: Record<AttendanceStatus, string> = {
  QUEUED: 'Na fila',
  IN_PROGRESS: 'Em atendimento',
  COMPLETED: 'Finalizado',
};

interface Props {
  /**
   * Contador no App: incrementa quando um atendimento é criado ou finalizado.
   * Mudança aqui dispara nova busca em GET /api/attendances.
   */
  historyVersion?: number;
  /**
   * Junto com historyVersion: true após criar (volta à página 1);
   * false após finalizar (mantém a página atual).
   */
  resetToFirstPage?: boolean;
}

export function AttendanceHistory({
  historyVersion = 0,
  resetToFirstPage = false,
}: Props) {
  const [page, setPage] = useState<Page<Attendance> | null>(null);
  const [pageIndex, setPageIndex] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadPage = useCallback(async (index: number) => {
    setLoading(true);
    setError(null);
    try {
      const data = await fetchAttendances(index, PAGE_SIZE);
      setPage(data);
      setPageIndex(data.number);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro ao carregar');
      setPage(null);
    } finally {
      setLoading(false);
    }
  }, []);

  // Paginação: Anterior / Próxima
  useEffect(() => {
    void loadPage(pageIndex);
  }, [pageIndex, loadPage]);

  // Sincronização com o App (criar ou finalizar atendimento)
  useEffect(() => {
    if (historyVersion === 0) {
      return;
    }
    if (resetToFirstPage) {
      setPageIndex(0);
      void loadPage(0);
      return;
    }
    void loadPage(pageIndex);
  }, [historyVersion, resetToFirstPage, loadPage, pageIndex]);

  const totalPages = page?.totalPages ?? 0;
  const canPrev = pageIndex > 0;
  const canNext = page != null && !page.last;

  return (
    <section className="panel history-panel" aria-labelledby="history-heading">
      <div className="history-header">
        <h2 id="history-heading">Histórico de atendimentos</h2>
        {page != null && (
          <span className="history-meta">
            {page.totalElements} registro{page.totalElements === 1 ? '' : 's'} · mais recentes primeiro
          </span>
        )}
      </div>

      {error && <p className="history-error">{error}</p>}

      {loading && !page && <p className="history-loading">Carregando…</p>}

      {page && page.content.length === 0 && (
        <p className="history-empty">Nenhum atendimento registrado ainda.</p>
      )}

      {page && page.content.length > 0 && (
        <>
          <div className="history-table-wrap">
            <table className="history-table">
              <thead>
                <tr>
                  <th>Cliente</th>
                  <th>Assunto</th>
                  <th>Time</th>
                  <th>Status</th>
                  <th>Criado em</th>
                </tr>
              </thead>
              <tbody>
                {page.content.map((a) => (
                  <tr key={a.id}>
                    <td>{a.customerName}</td>
                    <td>{a.subject}</td>
                    <td>{TEAM_LABELS[a.team]}</td>
                    <td>
                      <span className={`status-pill status-${a.status.toLowerCase()}`}>
                        {STATUS_LABELS[a.status]}
                      </span>
                    </td>
                    <td>
                      <time dateTime={a.createdAt}>
                        {new Date(a.createdAt).toLocaleString('pt-BR')}
                      </time>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <nav className="history-pagination" aria-label="Paginação do histórico">
            <button
              type="button"
              disabled={!canPrev || loading}
              onClick={() => setPageIndex((p) => Math.max(0, p - 1))}
            >
              Anterior
            </button>
            <span>
              Página {pageIndex + 1} de {Math.max(totalPages, 1)}
            </span>
            <button
              type="button"
              disabled={!canNext || loading}
              onClick={() => setPageIndex((p) => p + 1)}
            >
              Próxima
            </button>
          </nav>
        </>
      )}
    </section>
  );
}
