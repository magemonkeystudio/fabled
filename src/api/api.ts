import { browser }           from '$app/env';
import { writable }          from 'svelte/store';
import type FabledAttribute  from './fabled-attribute.svelte';
import type FabledClass      from '../data/class-store.svelte';
import type FabledSkill      from '../data/skill-store.svelte';
import type { FabledFolder } from '../data/folder-store.svelte';

export const toProperCase = (s: string) => {
	return s
		.replace('_', ' ')
		.toLowerCase()
		.replace(/^(.)|\s(.)/g, ($1) => $1.toUpperCase());
};

export const toEditorCase = (s: string) => {
	s = s.replace('_', ' ');
	return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
};

export const sort = <T extends FabledFolder | FabledClass | FabledSkill | FabledAttribute>(data: T[]): T[] => {
	return data.sort((a, b) => a.name.localeCompare(b.name));
};

export const localStore = <T>(key: string, def: T) => {
	let saved: T = def;
	if (browser) {
		if (localStorage.getItem(key) === null) {
			if (typeof def === 'string' || typeof def === 'number' || typeof def === 'boolean') {
				localStorage.setItem(key, def.toString());
			} else {
				localStorage.setItem(key, JSON.stringify(def));
			}
		}

		if (typeof def === 'number') saved = <T>parseFloat(<string>localStorage.getItem(key));
		else if (typeof def === 'boolean') saved = <T>(<string>localStorage.getItem(key) === 'true');
		else if (typeof def === 'string') saved = <T>localStorage.getItem(key);
		else saved = JSON.parse(<string>localStorage.getItem(key));
	}

	const { subscribe, set, update } = writable(saved);

	return {
		subscribe,
		set: (value: T) => {
			if (browser) {
				if (typeof value === 'string' || typeof value === 'number' || typeof value === 'boolean') {
					localStorage.setItem(key, value.toString());
				} else {
					localStorage.setItem(key, JSON.stringify(value));
				}
			}
			return set(value);
		},
		update
	};
};

export const parseBool = (val: unknown): boolean => {
	if (typeof val === 'boolean') return val;
	if (typeof val !== 'string') return false;
	return val.toLowerCase().trim() === 'true';
};