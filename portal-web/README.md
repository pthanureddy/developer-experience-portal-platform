# PortalWeb

This Angular 22 workspace contains the portal application, the buildable `portal-ui-kit` Angular library, and the `@portal/elements` Stencil component workspace. Stencil generates a standalone Angular proxy into `portal-ui-kit`; use the root scripts so that generation happens before Angular compilation.

## Development server

Run `npm start` for a development server at `http://localhost:4200/`. This builds both component libraries before starting Angular's development server.

## Code scaffolding

Run `ng generate component component-name` to generate a new component. You can also use `ng generate directive|pipe|service|class|guard|interface|enum|module`.

## Build

Run `npm run build` to build Stencil, `portal-ui-kit`, and the Angular application in dependency order. Build artifacts are written under `dist/`.

## Running unit tests

Run `npm test` to execute Stencil component tests with Vitest and Angular tests with Karma/ChromeHeadless. `npm run test:elements` and `npm run test:angular` run the suites independently.

## Running end-to-end tests

Run `ng e2e` to execute the end-to-end tests via a platform of your choice. To use this command, you need to first add a package that implements end-to-end testing capabilities.

## Further help

To get more help on the Angular CLI use `ng help` or go check out the [Angular CLI Overview and Command Reference](https://angular.dev/tools/cli) page.
