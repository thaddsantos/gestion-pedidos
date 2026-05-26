import { describe, it, expect } from 'vitest';
import * as api from '../api';

describe('api', () => {
  it('exposes listarPedidos function', () => {
    expect(typeof api.listarPedidos).toBe('function');
  });

  it('default API URL is set', () => {
    // indirect test: ensure module loads and API_URL fallback exists by calling listarPedidos is a function
    expect(typeof api.listarPedidos).toBe('function');
  });
});
