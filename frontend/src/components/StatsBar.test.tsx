import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { sampleDashboard } from '../test/fixtures';
import { StatsBar } from './StatsBar';

describe('StatsBar', () => {
  it('renders totals from dashboard', () => {
    render(
      <StatsBar
        dashboard={sampleDashboard({
          stats: { totalActive: 4, totalQueued: 2, totalCompleted: 7 },
        })}
        connected
      />,
    );

    expect(screen.getByText('4')).toBeInTheDocument();
    expect(screen.getByText('2')).toBeInTheDocument();
    expect(screen.getByText('7')).toBeInTheDocument();
    expect(screen.getByText('Tempo real')).toBeInTheDocument();
  });

  it('shows reconnecting badge when disconnected', () => {
    render(<StatsBar dashboard={sampleDashboard()} connected={false} />);
    expect(screen.getByText('Reconectando…')).toBeInTheDocument();
  });
});
