import { beforeAll, describe, expect, it, vi } from 'vitest';
import type FabledMechanic from '$api/components/mechanics.svelte';
import type { Unknown } from '$api/types';

vi.mock('$app/env', () => ({
  browser: true
}));

vi.mock('$app/navigation', () => ({
  goto: vi.fn(() => Promise.resolve())
}));

vi.mock('$app/paths', () => ({
  resolve: (path: string) => (path.startsWith('/') ? path : `/${path}`)
}));

vi.mock('$api/notification-service', () => ({
  notify: vi.fn()
}));

vi.mock('$api/socket/socket-connector', () => ({
  socketService: {
    onConnect: vi.fn(),
    offConnect: vi.fn(),
    onDisconnect: vi.fn(),
    connect: vi.fn(),
    getSkills: vi.fn(() => Promise.resolve([])),
    getClasses: vi.fn(() => Promise.resolve([])),
    getSkillYaml: vi.fn(() => Promise.resolve('')),
    getClassYaml: vi.fn(() => Promise.resolve(''))
  }
}));

type Registry = typeof import('$api/components/registry').default;
let registry: Registry;

beforeAll(async () => {
  const components = await import('$api/components/components.svelte');
  registry = (await import('$api/components/registry')).default;
  components.initComponents();
});

/** Loads a mechanic the same way a skill is loaded from yaml. */
const load = (mechanic: string, data: Unknown): FabledMechanic => {
  const [comp] = registry.deserializeComponents({
    [mechanic]: { type: 'mechanic', comment: '', data, children: {} }
  });
  return comp as FabledMechanic;
};

const saved = (comp: FabledMechanic) => comp.toYamlObj().data as Unknown;

const option = (comp: FabledMechanic, key: string) => {
  const opt = comp.data.find((o) => o.key === key);
  if (!opt) throw new Error(`${key} option is missing`);
  return opt;
};

describe('Value Lore Slot sum all', () => {
  it('offers the same Sum All option as Value Lore', () => {
    const slot = option(load('Value Lore Slot', {}), 'sum-all');
    const lore = option(load('Value Lore', {}), 'sum-all');
    expect(slot.name).toBe(lore.name);
    expect(slot.tooltip).toBe(lore.tooltip);
  });

  it('defaults an existing skill without the key to false', () => {
    expect(saved(load('Value Lore Slot', { key: 'lore', slot: 9 }))['sum-all']).toBe(false);
  });

  it('round-trips sum-all true', () => {
    expect(saved(load('Value Lore Slot', { 'sum-all': true }))['sum-all']).toBe(true);
  });
});

describe('Potion seconds', () => {
  it('documents -1 as an infinite duration', () => {
    expect(option(load('Potion', {}), 'seconds').tooltip).toContain('-1');
  });
});
