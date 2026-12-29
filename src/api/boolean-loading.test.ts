import { beforeAll, describe, expect, it, vi } from 'vitest';
import type FabledMechanic from '$api/components/mechanics.svelte';
import type { SkillYamlData, Unknown } from '$api/types';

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
let parseBool: typeof import('$api/api').parseBool;
let FabledSkill: typeof import('../data/skill-store.svelte').default;

beforeAll(async () => {
  const components = await import('$api/components/components.svelte');
  registry = (await import('$api/components/registry')).default;
  components.initComponents();
  parseBool = (await import('$api/api')).parseBool;
  FabledSkill = (await import('../data/skill-store.svelte')).default;
});

const cases: [unknown, boolean][] = [
  ['False', false],
  ['false', false],
  ['True', true],
  ['true', true],
  [' TRUE ', true],
  [true, true],
  [false, false]
];

describe('parseBool', () => {
  it.each(cases)('parses %j as %s', (input, expected) => {
    expect(parseBool(input)).toBe(expected);
  });

  it('does not throw on non-string, non-boolean input', () => {
    for (const v of [undefined, null, 0, 1, {}, []]) expect(parseBool(v)).toBe(false);
  });
});

describe('skill boolean loading', () => {
  const loadSkill = async (extra: Record<string, unknown>) => {
    const skill = new FabledSkill({ name: 'Test' });
    await skill.load({ name: 'Test', type: 'Dynamic', ...extra } as unknown as SkillYamlData);
    return skill;
  };

  it.each(cases)('needs-permission / cooldown-message %j -> %s', async (input, expected) => {
    const skill = await loadSkill({ 'needs-permission': input, 'cooldown-message': input });
    expect(skill.permission).toBe(expected);
    expect(skill.cooldownMessage).toBe(expected);
  });

  it('keeps defaults when keys are absent', async () => {
    const fresh = new FabledSkill({ name: 'Fresh' });
    const skill = await loadSkill({});
    expect(skill.permission).toBe(fresh.permission);
    expect(skill.cooldownMessage).toBe(fresh.cooldownMessage);
  });
});

const load = (data: Unknown, extra: Record<string, unknown> = {}): FabledMechanic => {
  const [comp] = registry.deserializeComponents({
    'Message': { type: 'mechanic', comment: '', data, children: {}, ...extra }
  } as never);
  return comp as FabledMechanic;
};

describe('mechanic counts', () => {
  it.each(cases)('counts %j -> %s', (input, expected) => {
    expect(load({ counts: input }).countsAsCast).toBe(expected);
  });

  it('defaults to true when undefined', () => {
    expect(load({}).countsAsCast).toBe(true);
  });
});

describe('preview enabled', () => {
  it.each(cases)('preview.enabled %j -> %s', (input, expected) => {
    expect(load({}, { preview: { enabled: input } }).enablePreview).toBe(expected);
  });
});
