import { useCallback, useEffect, useState } from 'react';
import { resolveWebSocketUrl } from '../lib/websocketUrl';
import type { DashboardSnapshot } from '../types';

export function useDashboard() {
  const [dashboard, setDashboard] = useState<DashboardSnapshot | null>(null);
  const [connected, setConnected] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let ws: WebSocket;
    let retryTimer: ReturnType<typeof setTimeout>;

    const connect = () => {
      ws = new WebSocket(
        resolveWebSocketUrl(
          window.location.protocol,
          window.location.host,
          import.meta.env.VITE_WS_URL,
        ),
      );

      ws.onopen = () => {
        setConnected(true);
        setError(null);
      };

      ws.onmessage = (event) => {
        try {
          const msg = JSON.parse(event.data) as {
            type: string;
            payload: DashboardSnapshot;
          };
          if (msg.type === 'dashboard') {
            setDashboard(msg.payload);
          }
        } catch {
          setError('Falha ao processar dados em tempo real');
        }
      };

      ws.onclose = () => {
        setConnected(false);
        retryTimer = setTimeout(connect, 2000);
      };

      ws.onerror = () => {
        setError('Conexão com o servidor interrompida');
      };
    };

    connect();

    return () => {
      clearTimeout(retryTimer);
      ws?.close();
    };
  }, []);

  const refresh = useCallback(async () => {
    const res = await fetch('/api/dashboard');
    if (res.ok) {
      setDashboard(await res.json());
    }
  }, []);

  return { dashboard, connected, error, refresh };
}
