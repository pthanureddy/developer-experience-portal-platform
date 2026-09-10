/* tslint:disable */
/* auto-generated angular directive proxies */
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, ElementRef, NgZone } from '@angular/core';

import { ProxyCmp } from './angular-component-lib/utils';

import type { Components } from '@portal/elements/components';

import { defineCustomElement as definePxStatusBadge } from '@portal/elements/components/px-status-badge.js';
@ProxyCmp({
  defineCustomElementFn: definePxStatusBadge,
  inputs: ['status']
})
@Component({
  selector: 'px-status-badge',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: '<ng-content></ng-content>',
  // eslint-disable-next-line @angular-eslint/no-inputs-metadata-property
  inputs: [{ name: 'status', required: true }],
})
export class PxStatusBadge {
  protected el: HTMLPxStatusBadgeElement;
  constructor(c: ChangeDetectorRef, r: ElementRef, protected z: NgZone) {
    c.detach();
    this.el = r.nativeElement;
  }
}


export declare interface PxStatusBadge extends Components.PxStatusBadge {}


