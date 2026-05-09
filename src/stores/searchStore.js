import { defineStore } from 'pinia'
import levelsApi from '@/services/creatorLevelsApi'

export const useSearchStore = defineStore('search', {
    state: () => ({
        criteria: {
            minClearRate: undefined,
            maxClearRate: undefined,
            minAttempts:  undefined,
            maxAttempts:  undefined,
            themes:       undefined,
            q:            undefined,
            maxResults:   undefined,
        },
        results:  [],
        loading:  false,
        error:    null,
    }),
    actions: {
        setCriteria(criteria) {
            this.criteria = { ...this.criteria, ...criteria };
        },
        resetCriteria() {
            this.criteria = {
                minClearRate: undefined,
                maxClearRate: undefined,
                minAttempts:  undefined,
                maxAttempts:  undefined,
                themes:       undefined,
                q:            undefined,
                maxResults:   undefined,
            };
        },
        async search() {
            this.loading = true;
            this.error   = null;
            try {
                this.results = await levelsApi.searchLevels(this.criteria);
            } catch (e) {
                this.error   = e.message;
                this.results = [];
            } finally {
                this.loading = false;
            }
        },
        async randomMatch() {
            this.loading = true;
            this.error   = null;
            try {
                return await levelsApi.randomMatch(this.criteria);
            } catch (e) {
                this.error = e.message;
                return null;
            } finally {
                this.loading = false;
            }
        }
    }
})