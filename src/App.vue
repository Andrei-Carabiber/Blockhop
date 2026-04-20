<script>
import NavigationBar from './components/NavigationBar.vue';

export default {
  components: { NavigationBar },

  mounted() {
    document.addEventListener('click', () => {
      document.body.classList.remove('pulse-click');
      void document.body.offsetWidth; // force reflow to restart animation
      document.body.classList.add('pulse-click');
    });

    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)');
    const applyTheme = (e) => document.documentElement.classList.toggle('dark', e.matches);
    applyTheme(prefersDark);
    prefersDark.addEventListener('change', applyTheme);
  },
  beforeUnmount() {
    this.darkMatcher.removeEventListener('change', this.applyTheme);
  }
}
</script>

<template>
  <NavigationBar />

</template>

<style scoped>
header {
  line-height: 1.5;
  max-height: 100vh;
}

.logo {
  display: block;
  margin: 0 auto 2rem;
}

nav {
  width: 100%;
  font-size: 12px;
  text-align: center;
  margin-top: 2rem;
}

nav a.router-link-exact-active {
  color: var(--color-text);
}

nav a.router-link-exact-active:hover {
  background-color: transparent;
}

nav a {
  display: inline-block;
  padding: 0 1rem;
  border-left: 1px solid var(--color-border);
}

nav a:first-of-type {
  border: 0;
}

@media (min-width: 1024px) {
  header {
    display: flex;
    flex-direction: column;
    align-items: center;
  }

  .logo {
    margin: 0 auto 2rem;
  }

  nav {
    text-align: center;
    font-size: 1rem;
    padding: 1rem 0;
    margin-top: 1rem;
  }
}
</style>