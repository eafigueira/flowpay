import { act, renderHook, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { sampleDashboard } from '../test/fixtures';
import { useDashboard } from './useDashboard';

class MockWebSocket {
  static instances: MockWebSocket[] = [];
  onopen: (() => void) | null = null;
  onmessage: ((event: { data: string }) => void) | null = null;
  onclose: (() => void) | null = null;
  onerror: (() => void) | null = null;
  readyState = 1;
  close = vi.fn();

  constructor(public url: string) {
    MockWebSocket.instances.push(this);
    queueMicrotask(() => this.onopen?.());
  }

  static reset() {
    MockWebSocket.instances = [];
  }
}

describe('useDashboard', () => {
  beforeEach(() => {
    MockWebSocket.reset();
    vi.stubGlobal('WebSocket', MockWebSocket as unknown as typeof WebSocket);
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('connects and applies dashboard payload from websocket', async () => {
    const { result } = renderHook(() => useDashboard());

    await waitFor(() => expect(result.current.connected).toBe(true));

    const socket = MockWebSocket.instances[0]!;
    const payload = sampleDashboard({ stats: { totalActive: 9, totalQueued: 1, totalCompleted: 3 } });

    act(() => {
      socket.onmessage?.({
        data: JSON.stringify({ type: 'dashboard', payload }),
      });
    });

    expect(result.current.dashboard?.stats.totalActive).toBe(9);
    expect(result.current.error).toBeNull();
  });

  it('refresh loads dashboard via http', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        json: async () => sampleDashboard({ stats: { totalActive: 2, totalQueued: 0, totalCompleted: 1 } }),
      }),
    );

    const { result } = renderHook(() => useDashboard());

    await act(async () => {
      await result.current.refresh();
    });

    expect(result.current.dashboard?.stats.totalActive).toBe(2);
  });
});
