import { describe, expect, h, it, render } from '@stencil/vitest';

describe('px-status-badge', () => {
  it('renders status text and a non-color accessible label inside shadow DOM', async () => {
    const { root } = await render(<px-status-badge status="MAINTENANCE"></px-status-badge>);
    const shadowRoot = root.shadowRoot;

    expect(shadowRoot).not.toBeNull();
    expect(shadowRoot?.textContent).toContain('Application status: Maintenance');
    expect(shadowRoot?.querySelector('.badge')).toHaveClass('badge--maintenance');
    expect(shadowRoot?.querySelector('.badge__indicator')?.getAttribute('aria-hidden')).toBe('true');
  });

  it('reacts to property changes', async () => {
    const { root, setProps } = await render(<px-status-badge status="AVAILABLE"></px-status-badge>);

    await setProps({ status: 'DEGRADED' });

    expect(root.shadowRoot?.textContent).toContain('Degraded');
    expect(root.shadowRoot?.querySelector('.badge')).toHaveClass('badge--degraded');
    expect(root.getAttribute('status')).toBe('DEGRADED');
  });

  it('renders an honest fallback when an invalid runtime value crosses the custom-element boundary', async () => {
    const { root, setProps } = await render(<px-status-badge status="AVAILABLE"></px-status-badge>);

    await setProps({ status: 'UNRECOGNIZED' as 'AVAILABLE' });

    expect(root.shadowRoot?.textContent).toContain('Application status: Unknown');
    expect(root.shadowRoot?.querySelector('.badge')).toHaveClass('badge--unknown');
  });
});
