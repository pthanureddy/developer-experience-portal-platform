import type { Config } from '@stencil/core';
import { angularOutputTarget } from '@stencil/angular-output-target';

export const config: Config = {
  namespace: 'portalElements',
  buildDist: true,
  sourceMap: true,
  outputTargets: [
    {
      type: 'dist',
      esmLoaderPath: '../loader'
    },
    {
      type: 'dist-custom-elements',
      customElementsExportBehavior: 'single-export-module',
      externalRuntime: false
    },
    angularOutputTarget({
      componentCorePackage: '@portal/elements',
      directivesProxyFile: '../portal-ui-kit/src/lib/stencil-generated/components.ts',
      outputType: 'standalone'
    })
  ]
};
