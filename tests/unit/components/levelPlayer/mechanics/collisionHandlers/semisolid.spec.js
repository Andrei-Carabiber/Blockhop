import { describe, it, expect } from 'vitest';
import { semisolidShouldBeSensor } from '@/components/levelPlayer/mechanics/semisolidLogic.js';
import { SEMISOLID_LANDING_TOLERANCE } from "@/components/levelPlayer/mechanics/constants.js";

describe('semisolidShouldBeSensor', () => {
    const platformTop = 1000;

    it('should be a sensor when jumping up (negative velocity)', () => {
        expect(semisolidShouldBeSensor(1100, platformTop, -5)).toBe(true);
        expect(semisolidShouldBeSensor(1000, platformTop, -5)).toBe(true);
        expect(semisolidShouldBeSensor(900, platformTop, -5)).toBe(true);
    });

    it('should be solid when standing on top or falling slowly above threshold', () => {
        // Above the platform
        expect(semisolidShouldBeSensor(990, platformTop, 0)).toBe(false);
        // Inside the tolerance zone (e.g., 1005 is less than 1020)
        expect(semisolidShouldBeSensor(platformTop + 5, platformTop, 0)).toBe(false);
    });

    it('should be a sensor when below the tolerance threshold', () => {
        // Just past the 20px tolerance
        expect(semisolidShouldBeSensor(platformTop + SEMISOLID_LANDING_TOLERANCE + 1, platformTop, 1)).toBe(true);
    });

    it('should stay solid during fast falls to prevent tunneling', () => {
        // Fast fall (vy=15) uses double tolerance (40px).
        // 1030 is > platformTop + 20, but < platformTop + 40.
        expect(semisolidShouldBeSensor(platformTop + 30, platformTop, 15)).toBe(false);
    });
});