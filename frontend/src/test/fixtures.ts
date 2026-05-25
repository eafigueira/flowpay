import type { AgentView, Attendance, DashboardSnapshot, TeamQueueView } from '../types';

export const sampleAttendance = (overrides: Partial<Attendance> = {}): Attendance => ({
  id: 'att-1',
  customerName: 'Maria',
  subject: 'Problemas com cartão',
  team: 'CARDS',
  status: 'IN_PROGRESS',
  agentId: 'agent-cards-1',
  createdAt: '2026-05-21T12:00:00.000Z',
  startedAt: '2026-05-21T12:01:00.000Z',
  completedAt: null,
  ...overrides,
});

export const sampleAgent = (overrides: Partial<AgentView> = {}): AgentView => ({
  id: 'agent-cards-1',
  name: 'Ana Silva',
  team: 'CARDS',
  activeCount: 1,
  maxConcurrent: 3,
  attendances: [sampleAttendance()],
  ...overrides,
});

export const sampleQueue = (overrides: Partial<TeamQueueView> = {}): TeamQueueView => ({
  team: 'CARDS',
  teamLabel: 'Time Cartões',
  queueLength: 0,
  queued: [],
  ...overrides,
});

export const sampleDashboard = (
  overrides: Partial<DashboardSnapshot> = {},
): DashboardSnapshot => ({
  agents: [sampleAgent()],
  queues: [sampleQueue()],
  stats: { totalActive: 1, totalQueued: 0, totalCompleted: 0 },
  recentCompleted: [],
  ...overrides,
});
