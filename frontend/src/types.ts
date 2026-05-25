export type Team = 'CARDS' | 'LOANS' | 'OTHER';

export type AttendanceStatus = 'QUEUED' | 'IN_PROGRESS' | 'COMPLETED';

export interface Attendance {
  id: string;
  customerName: string;
  subject: string;
  team: Team;
  status: AttendanceStatus;
  agentId: string | null;
  createdAt: string;
  startedAt: string | null;
  completedAt: string | null;
}

export interface AgentView {
  id: string;
  name: string;
  team: Team;
  activeCount: number;
  maxConcurrent: number;
  attendances: Attendance[];
}

export interface TeamQueueView {
  team: Team;
  teamLabel: string;
  queueLength: number;
  queued: Attendance[];
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}

export interface DashboardSnapshot {
  agents: AgentView[];
  queues: TeamQueueView[];
  stats: {
    totalActive: number;
    totalQueued: number;
    totalCompleted: number;
  };
  recentCompleted: Attendance[];
}
