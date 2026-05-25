import { describe, expect, it } from 'vitest';
import { resolveWebSocketUrl } from './websocketUrl';

describe('resolveWebSocketUrl', () => {
  it('uses env url when provided', () => {
    expect(resolveWebSocketUrl('http:', 'localhost:8080', 'ws://custom/ws')).toBe(
      'ws://custom/ws',
    );
  });

  it('builds ws url from http host', () => {
    expect(resolveWebSocketUrl('http:', 'localhost:8080')).toBe('ws://localhost:8080/ws');
  });

  it('builds wss url from https host', () => {
    expect(resolveWebSocketUrl('https:', 'app.flowpay.com')).toBe('wss://app.flowpay.com/ws');
  });
});
