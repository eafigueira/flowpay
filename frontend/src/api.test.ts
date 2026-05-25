import { afterEach, describe, expect, it, vi } from 'vitest';
import { completeAttendance, createAttendance, fetchAttendances, fetchSubjects } from './api';

describe('api', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('createAttendance posts payload and returns body', async () => {
    const body = {
      id: '1',
      customerName: 'Maria',
      subject: 'Problemas com cartão',
      team: 'CARDS',
      status: 'IN_PROGRESS',
      agentId: 'a1',
      createdAt: '',
      startedAt: null,
      completedAt: null,
    };
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        json: async () => body,
      }),
    );

    const result = await createAttendance('Maria', 'Problemas com cartão');

    expect(fetch).toHaveBeenCalledWith('/api/attendances', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ customerName: 'Maria', subject: 'Problemas com cartão' }),
    });
    expect(result).toEqual(body);
  });

  it('createAttendance throws server error message', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: false,
        json: async () => ({ error: 'Nome inválido' }),
      }),
    );

    await expect(createAttendance('', 'x')).rejects.toThrow('Nome inválido');
  });

  it('completeAttendance calls correct endpoint', async () => {
    const body = { id: '1', status: 'COMPLETED' };
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        json: async () => body,
      }),
    );

    await completeAttendance('1');

    expect(fetch).toHaveBeenCalledWith('/api/attendances/1/complete', { method: 'POST' });
  });

  it('fetchAttendances requests paginated endpoint', async () => {
    const data = {
      content: [],
      totalElements: 0,
      totalPages: 0,
      number: 0,
      size: 10,
      first: true,
      last: true,
    };
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        json: async () => data,
      }),
    );

    await expect(fetchAttendances(1, 10)).resolves.toEqual(data);
    expect(fetch).toHaveBeenCalledWith('/api/attendances?page=1&size=10');
  });

  it('fetchSubjects returns predefined list', async () => {
    const data = {
      predefined: ['Problemas com cartão', 'Contratação de empréstimo'],
      hint: 'hint',
    };
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        json: async () => data,
      }),
    );

    await expect(fetchSubjects()).resolves.toEqual(data);
  });
});
