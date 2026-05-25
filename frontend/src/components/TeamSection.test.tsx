import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import * as api from '../api';
import { sampleAgent, sampleAttendance, sampleQueue } from '../test/fixtures';
import { TeamSection } from './TeamSection';

describe('TeamSection', () => {
  it('renders queue and agent attendances', () => {
    render(
      <TeamSection
        queue={sampleQueue({
          queueLength: 1,
          queued: [sampleAttendance({ id: 'q1', customerName: 'Na fila', status: 'QUEUED' })],
        })}
        agents={[sampleAgent()]}
      />,
    );

    expect(screen.getByText('Time Cartões')).toBeInTheDocument();
    expect(screen.getByText('Fila: 1')).toBeInTheDocument();
    expect(screen.getByText('Na fila')).toBeInTheDocument();
    expect(screen.getByText('Maria')).toBeInTheDocument();
    expect(screen.getByText('1/3')).toBeInTheDocument();
  });

  it('shows available label when agent has no attendances', () => {
    render(
      <TeamSection
        queue={sampleQueue()}
        agents={[sampleAgent({ activeCount: 0, attendances: [] })]}
      />,
    );

    expect(screen.getByText('Disponível')).toBeInTheDocument();
  });

  it('calls completeAttendance when finalizar is clicked', async () => {
    const user = userEvent.setup();
    const completeSpy = vi.spyOn(api, 'completeAttendance').mockResolvedValue(
      sampleAttendance({ status: 'COMPLETED' }),
    );

    render(
      <TeamSection
        queue={sampleQueue()}
        agents={[sampleAgent({ attendances: [sampleAttendance({ id: 'att-99' })] })]}
      />,
    );

    await user.click(screen.getByRole('button', { name: 'Finalizar' }));

    expect(completeSpy).toHaveBeenCalledWith('att-99');
  });

  it('notifies parent when attendance is completed', async () => {
    const user = userEvent.setup();
    const onChanged = vi.fn();
    vi.spyOn(api, 'completeAttendance').mockResolvedValue(
      sampleAttendance({ status: 'COMPLETED' }),
    );

    render(
      <TeamSection
        queue={sampleQueue()}
        agents={[sampleAgent({ attendances: [sampleAttendance({ id: 'att-99' })] })]}
        onAttendanceChanged={onChanged}
      />,
    );

    await user.click(screen.getByRole('button', { name: 'Finalizar' }));

    expect(onChanged).toHaveBeenCalledOnce();
  });
});
