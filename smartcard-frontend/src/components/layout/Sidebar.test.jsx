// Runtime validation coverage for: responsive sidebar labels and collapsed navigation.
import { describe, expect, it, vi } from 'vitest'
import { renderToStaticMarkup } from 'react-dom/server'
import { MemoryRouter } from 'react-router-dom'
import Sidebar from './Sidebar'

function renderSidebar(collapsed) {
  return renderToStaticMarkup(
    <MemoryRouter>
      <Sidebar
        user={{ id: 1, username: 'Learner', role: 'USER' }}
        collapsed={collapsed}
        mobileOpen={false}
        onToggleCollapsed={vi.fn()}
        onCloseMobile={vi.fn()}
        onLogout={vi.fn()}
      />
    </MemoryRouter>,
  )
}

describe('Sidebar navigation labels', () => {
  it('shows menu text when expanded', () => {
    const markup = renderSidebar(false)

    expect(markup).toContain('Trang chủ')
    expect(markup).toContain('Bộ thẻ')
    expect(markup).toContain('sidebar-nav-label')
    expect(markup).toContain('aria-label="Thu gọn thanh bên"')
  })

  it('uses icon-only links with accessible tooltips when collapsed', () => {
    const markup = renderSidebar(true)

    expect(markup).not.toContain('sidebar-nav-label')
    expect(markup).toContain('title="Trang chủ"')
    expect(markup).toContain('title="Bộ thẻ"')
    expect(markup).toContain('aria-label="Mở rộng thanh bên"')
  })
})
