import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import * as api from '../api';
import { AttendanceHistory } from './AttendanceHistory';

const samplePage = {
  content: [
    {
      id: '2',
      customerName: 'Maria',
      subject: 'Cartão',
      team: 'CARDS' as const,
      status: 'IN_PROGRESS' as const,
      agentId: 'a1',
      createdAt: '2026-05-21T12:00:00Z',
      startedAt: '2026-05-21T12:00:01Z',
      completedAt: null,
    },
    {
      id: '1',
      customerName: 'João',
      subject: 'Empréstimo',
      team: 'LOANS' as const,
      status: 'COMPLETED' as const,
      agentId: 'a2',
      createdAt: '2026-05-21T11:00:00Z',
      startedAt: '2026-05-21T11:00:01Z',
      completedAt: '2026-05-21T11:30:00Z',
    },
  ],
  totalElements: 5,
  totalPages: 3,
  number: 0,
  size: 10,
  first: true,
  last: false,
};

describe('AttendanceHistory', () => {
  beforeEach(() => {
    vi.spyOn(api, 'fetchAttendances').mockResolvedValue(samplePage);
  });

  it('renders paginated attendances', async () => {
    render(<AttendanceHistory />);

    await waitFor(() => {
      expect(screen.getByText('Maria')).toBeInTheDocument();
      expect(screen.getByText('João')).toBeInTheDocument();
    });

    expect(screen.getByText(/5 registros/)).toBeInTheDocument();
    expect(screen.getByText('Página 1 de 3')).toBeInTheDocument();
    expect(api.fetchAttendances).toHaveBeenCalledWith(0, 10);
  });

  it('loads next page when clicking Próxima', async () => {
    const user = userEvent.setup();
    const fetchSpy = vi.spyOn(api, 'fetchAttendances');
    fetchSpy
      .mockResolvedValueOnce(samplePage)
      .mockResolvedValueOnce({
        ...samplePage,
        number: 1,
        first: false,
        last: true,
        content: [
          {
            ...samplePage.content[0],
            id: '0',
            customerName: 'Ana',
          },
        ],
      });

    render(<AttendanceHistory />);

    await waitFor(() => expect(screen.getByText('Maria')).toBeInTheDocument());

    await user.click(screen.getByRole('button', { name: 'Próxima' }));

    await waitFor(() => {
      expect(fetchSpy).toHaveBeenCalledWith(1, 10);
      expect(screen.getByText('Ana')).toBeInTheDocument();
    });
  });

  it('reloads current page when historyVersion bumps without resetToFirstPage', async () => {
    const fetchSpy = vi.spyOn(api, 'fetchAttendances');
    fetchSpy
      .mockResolvedValueOnce(samplePage)
      .mockResolvedValueOnce({
        ...samplePage,
        content: [
          {
            ...samplePage.content[0],
            status: 'COMPLETED' as const,
          },
        ],
      });

    const { rerender } = render(
      <AttendanceHistory historyVersion={0} resetToFirstPage={false} />,
    );

    await waitFor(() => expect(fetchSpy).toHaveBeenCalledWith(0, 10));

    rerender(<AttendanceHistory historyVersion={1} resetToFirstPage={false} />);

    await waitFor(() => {
      expect(fetchSpy).toHaveBeenCalledTimes(2);
      expect(screen.getByText('Finalizado')).toBeInTheDocument();
    });
  });

  it('reloads first page when historyVersion bumps with resetToFirstPage', async () => {
    const fetchSpy = vi.spyOn(api, 'fetchAttendances');
    const { rerender } = render(
      <AttendanceHistory historyVersion={0} resetToFirstPage />,
    );

    await waitFor(() => expect(fetchSpy).toHaveBeenCalledWith(0, 10));

    rerender(<AttendanceHistory historyVersion={1} resetToFirstPage />);

    await waitFor(() => expect(fetchSpy.mock.calls.filter((c) => c[0] === 0).length).toBeGreaterThan(0));
  });
});
