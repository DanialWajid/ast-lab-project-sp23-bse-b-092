const { defineConfig } = require("cypress");

module.exports = defineConfig({
  e2e: {
    baseUrl: "https://www.saucedemo.com",
    chromeWebSecurity: false,
    blockHosts: ["*backtrace.io"],
    viewportWidth: 1280,
    viewportHeight: 800,
    screenshotOnRunFailure: true,
    video: false,
    defaultCommandTimeout: 10000,
    pageLoadTimeout: 45000,
    setupNodeEvents(on, config) {
      return config;
    },
  },
});
