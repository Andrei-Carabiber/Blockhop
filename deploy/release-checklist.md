# Pre-Release Checklist
- [ ] All tests are passing on the `dev` branch.
- [ ] SonarQube reports zero new issues (bugs, code smells, vulnerabilities) and coverage is above 80%.
- [ ] Version number bumped following semantic versioning (`vX.Y.Z`).
- [ ] Changelog or release notes updated.
- [ ] Git tag created and pushed successfully.
- [ ] CI build pipeline is green.
- [ ] Backend and frontend images are visible in the GitLab Container Registry.
- [ ] `backend/deploy/.env.example` audited (no actual secrets or default root/root credentials committed).
- [ ] Deployment runbook tested and verified.