export function resolveWebSocketUrl(
  protocol: string = window.location.protocol,
  host: string = window.location.host,
  envUrl?: string,
): string {
  if (envUrl) {
    return envUrl;
  }
  const wsProtocol = protocol === 'https:' ? 'wss:' : 'ws:';
  return `${wsProtocol}//${host}/ws`;
}
