import type { Attendance, Page } from './types';

export async function createAttendance(
  customerName: string,
  subject: string,
): Promise<Attendance> {
  const res = await fetch('/api/attendances', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ customerName, subject }),
  });
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new Error(body.error ?? 'Erro ao criar atendimento');
  }
  return res.json();
}

export async function completeAttendance(id: string): Promise<Attendance> {
  const res = await fetch(`/api/attendances/${id}/complete`, { method: 'POST' });
  if (!res.ok) {
    const body = await res.json().catch(() => ({}));
    throw new Error(body.error ?? 'Erro ao finalizar atendimento');
  }
  return res.json();
}

export async function fetchAttendances(
  page = 0,
  size = 10,
): Promise<Page<Attendance>> {
  const params = new URLSearchParams({
    page: String(page),
    size: String(size),
  });
  const res = await fetch(`/api/attendances?${params}`);
  if (!res.ok) {
    throw new Error('Erro ao carregar histórico de atendimentos');
  }
  return res.json();
}

export async function fetchSubjects(): Promise<{  predefined: string[];
  hint: string;
}> {
  const res = await fetch('/api/attendances/subjects');
  return res.json();
}
