import { AnimatePresence, motion } from 'framer-motion'
import {
  BookOpen,
  ChevronRight,
  ClipboardCheck,
  Home,
  Layers,
  Menu,
  Plus,
  Search,
  X,
} from 'lucide-react'
import { useEffect, useMemo, useRef, useState } from 'react'
import { Link, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { deckService } from '../../common/api/services/deckService'
import { examService } from '../../common/api/services/examService'
import { useAuth } from '../../common/hooks/authentication/AuthProvider'
import Sidebar from './Sidebar'

const routeTitles = {
  '/': 'Trang chủ',
  '/decks': 'Bộ thẻ',
  '/exams': 'Kiểm tra',
  '/profile': 'Tài khoản',
  '/analytics': 'Tiến độ học',
}

function getBreadcrumbs(pathname) {
  const segments = pathname.split('/').filter(Boolean)
  if (!segments.length) return [{ label: 'SmartCard', to: '/' }, { label: 'Trang chủ' }]

  const firstPath = `/${segments[0]}`
  const crumbs = [
    { label: 'SmartCard', to: '/' },
    { label: routeTitles[firstPath] || 'Trang', to: firstPath },
  ]
  if (segments.length > 1) crumbs.push({ label: 'Chi tiết bộ thẻ' })
  return crumbs
}

function getDeckOwnerUsername(deck) {
  return deck.user?.username || deck.createdBy || ''
}

export default function AppLayout() {
  const { user, logout } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const searchInputRef = useRef(null)
  const [collapsed, setCollapsed] = useState(() => {
    try {
      return window.localStorage.getItem('smartcard-sidebar-collapsed') === 'true'
    } catch {
      return false
    }
  })
  const [mobileOpen, setMobileOpen] = useState(false)
  const [searchOpen, setSearchOpen] = useState(false)
  const [searchTerm, setSearchTerm] = useState('')
  const [searchResults, setSearchResults] = useState([])
  const [searching, setSearching] = useState(false)
  const [searchError, setSearchError] = useState('')
  const breadcrumbs = useMemo(() => getBreadcrumbs(location.pathname), [location.pathname])

  useEffect(() => {
    try {
      window.localStorage.setItem('smartcard-sidebar-collapsed', String(collapsed))
    } catch {
      // The sidebar remains usable when browser storage is unavailable.
    }
  }, [collapsed])

  useEffect(() => {
    const handleShortcut = (event) => {
      if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 'k') {
        event.preventDefault()
        setSearchOpen(true)
      } else if (event.key === 'Escape') {
        setSearchOpen(false)
        setMobileOpen(false)
      }
    }
    window.addEventListener('keydown', handleShortcut)
    return () => window.removeEventListener('keydown', handleShortcut)
  }, [])

  useEffect(() => {
    if (searchOpen) searchInputRef.current?.focus()
  }, [searchOpen])

  useEffect(() => {
    const query = searchTerm.trim().toLocaleLowerCase()
    if (!searchOpen || query.length < 2) {
      setSearchResults([])
      setSearching(false)
      setSearchError('')
      return undefined
    }

    let cancelled = false
    const timeoutId = window.setTimeout(async () => {
      setSearching(true)
      setSearchError('')
      try {
        const [deckResponse, examResponse, mineResponse] = await Promise.all([
          deckService.getAll(),
          examService.getAll(),
          user ? examService.getMine().catch(() => ({ data: [] })) : Promise.resolve({ data: [] }),
        ])
        if (cancelled) return

        const decks = (Array.isArray(deckResponse.data) ? deckResponse.data : [])
          .filter((deck) => deck.isPublic || getDeckOwnerUsername(deck) === user?.username)
          .filter((deck) => `${deck.title || ''} ${deck.description || ''} ${deck.subject || ''}`
            .toLocaleLowerCase().includes(query))
          .map((deck) => ({
            id: `deck-${deck.id}`,
            title: deck.title,
            detail: deck.subject || 'Bộ thẻ',
            to: `/decks/${deck.id}`,
            icon: Layers,
          }))

        const examsById = new Map()
        const allExams = [
          ...(Array.isArray(examResponse.data) ? examResponse.data : []),
          ...(Array.isArray(mineResponse.data) ? mineResponse.data : []),
        ]
        allExams.forEach((exam) => examsById.set(exam.id, exam))
        const exams = [...examsById.values()]
          .filter((exam) => exam.public === true || exam.isPublic === true || exam.createdBy === user?.username)
          .filter((exam) => `${exam.title || ''} ${exam.description || ''}`
            .toLocaleLowerCase().includes(query))
          .map((exam) => ({
            id: `exam-${exam.id}`,
            title: exam.title,
            detail: 'Bài kiểm tra',
            to: '/exams',
            icon: ClipboardCheck,
          }))
        setSearchResults([...decks, ...exams].slice(0, 8))
      } catch {
        if (!cancelled) {
          setSearchError('Không thể tìm kiếm lúc này. Hãy thử lại sau.')
          setSearchResults([])
        }
      } finally {
        if (!cancelled) setSearching(false)
      }
    }, 220)

    return () => {
      cancelled = true
      window.clearTimeout(timeoutId)
    }
  }, [searchOpen, searchTerm, user])

  useEffect(() => {
    setMobileOpen(false)
    setSearchOpen(false)
  }, [location.pathname])

  const closeSearch = () => {
    setSearchOpen(false)
    setSearchTerm('')
    setSearchResults([])
    setSearchError('')
  }

  const openSearchResult = (to) => {
    closeSearch()
    navigate(to)
  }

  return (
    <div className={`app-shell ${collapsed ? 'has-collapsed-sidebar' : ''}`}>
      <Sidebar
        user={user}
        collapsed={collapsed}
        mobileOpen={mobileOpen}
        onToggleCollapsed={() => setCollapsed((value) => !value)}
        onCloseMobile={() => setMobileOpen(false)}
        onLogout={logout}
      />

      <div className="app-main">
        <header className="app-header">
          <div className="app-header-inner">
            <div className="header-location">
              <button
                type="button"
                className="header-mobile-menu"
                aria-label={mobileOpen ? 'Đóng menu' : 'Mở menu'}
                aria-expanded={mobileOpen}
                onClick={() => setMobileOpen((value) => !value)}
              >
                {mobileOpen ? <X size={20} /> : <Menu size={20} />}
              </button>
              <nav className="breadcrumbs" aria-label="Đường dẫn">
                {breadcrumbs.map((crumb, index) => (
                  <span className="breadcrumb-item" key={`${crumb.label}-${index}`}>
                    {index > 0 && <ChevronRight size={14} aria-hidden="true" />}
                    {crumb.to ? (
                      <Link className={index === breadcrumbs.length - 1 ? 'current' : ''} to={crumb.to}>
                        {crumb.label}
                      </Link>
                    ) : <span className="current">{crumb.label}</span>}
                  </span>
                ))}
              </nav>
            </div>

            <button type="button" className="quick-search-trigger" onClick={() => setSearchOpen(true)}>
              <Search size={18} />
              <span>Tìm kiếm nhanh...</span>
              <kbd>Ctrl K</kbd>
            </button>

            <div className="header-actions">
              {user ? (
                <Link className="header-create-button" to="/decks?create=1">
                  <Plus size={17} />
                  <span>Tạo bộ thẻ</span>
                </Link>
              ) : (
                <>
                  <Link className="header-login-button" to="/login">Đăng nhập</Link>
                  <Link className="header-register-button" to="/signup">Đăng ký</Link>
                </>
              )}
              {user && (
                <Link className="header-user-badge" to="/profile" title="Mở tài khoản">
                  {user.avatarUrl
                    ? <img src={user.avatarUrl} alt="" />
                    : <span className="header-avatar-fallback">{(user.displayName || user.username)?.charAt(0)?.toUpperCase() || 'U'}</span>}
                  <span className="header-user-details">
                    <strong>{user.displayName || user.username}</strong>
                    <small>{user.role === 'ADMIN' ? 'Admin' : 'User'}</small>
                  </span>
                </Link>
              )}
            </div>
          </div>
        </header>

        <main className="app-content">
          <Outlet />
        </main>

        <footer className="app-footer">
          <div className="footer-main">
            <section className="footer-brand">
              <Link className="footer-logo" to="/">
                <span className="sidebar-brand-mark"><BookOpen size={18} /></span>
                <strong>SmartCard</strong>
              </Link>
              <p>Nền tảng học tập Flashcard 3D &amp; Ôn thi thông minh.</p>
            </section>
            <nav className="footer-links" aria-label="Điều hướng nhanh">
              <h2>Điều hướng nhanh</h2>
              <Link to="/">Trang chủ</Link>
              <Link to="/decks">Bộ thẻ của bạn</Link>
              <Link to="/exams">Làm bài kiểm tra</Link>
              <Link to="/profile">Thông tin tài khoản</Link>
            </nav>
            <section className="footer-shortcuts">
              <h2>Phím tắt học tập</h2>
              <p><kbd>Space</kbd><span>Lật thẻ 3D</span></p>
              <p><kbd>←</kbd><kbd>→</kbd><span>Chuyển thẻ</span></p>
              <p><kbd>1</kbd><kbd>2</kbd><span>Ôn lại / Đã nhớ</span></p>
            </section>
          </div>
          <div className="footer-bottom">
            <span>© 2026 SmartCard. Học thông minh mỗi ngày.</span>
            <span>Học tập hiệu quả, từng thẻ một.</span>
          </div>
        </footer>
      </div>

      <AnimatePresence>
        {searchOpen && (
          <motion.div
            className="quick-search-backdrop"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            onMouseDown={(event) => {
              if (event.target === event.currentTarget) closeSearch()
            }}
          >
            <motion.section
              className="quick-search-dialog"
              role="dialog"
              aria-modal="true"
              aria-labelledby="quick-search-title"
              initial={{ opacity: 0, y: -14, scale: 0.98 }}
              animate={{ opacity: 1, y: 0, scale: 1 }}
              exit={{ opacity: 0, y: -8, scale: 0.99 }}
              transition={{ duration: 0.18 }}
            >
              <h2 id="quick-search-title">Tìm kiếm nhanh</h2>
              <label className="quick-search-field">
                <Search size={19} />
                <input
                  ref={searchInputRef}
                  type="search"
                  placeholder="Tìm bộ thẻ hoặc bài kiểm tra..."
                  value={searchTerm}
                  onChange={(event) => setSearchTerm(event.target.value)}
                />
                <kbd>ESC</kbd>
              </label>
              <div className="quick-search-results" aria-live="polite">
                {searchTerm.trim().length < 2 ? (
                  <p className="quick-search-hint">Nhập ít nhất 2 ký tự để tìm trong bộ thẻ và bài kiểm tra.</p>
                ) : searching ? (
                  <p className="quick-search-hint">Đang tìm kiếm...</p>
                ) : searchError ? (
                  <p className="quick-search-hint is-error">{searchError}</p>
                ) : searchResults.length ? (
                  searchResults.map((result) => {
                    const Icon = result.icon
                    return (
                      <button
                        key={result.id}
                        type="button"
                        className="quick-search-result"
                        onClick={() => openSearchResult(result.to)}
                      >
                        <span className="quick-search-result-icon"><Icon size={17} /></span>
                        <span className="quick-search-result-text">
                          <strong>{result.title}</strong>
                          <small>{result.detail}</small>
                        </span>
                        <ChevronRight size={16} />
                      </button>
                    )
                  })
                ) : (
                  <p className="quick-search-hint">Không tìm thấy kết quả phù hợp.</p>
                )}
              </div>
              <div className="quick-search-footer">
                <span><Home size={13} /> Trang chủ</span>
                <span><Layers size={13} /> Bộ thẻ</span>
                <span><ClipboardCheck size={13} /> Kiểm tra</span>
                <button type="button" onClick={closeSearch}><X size={14} /> Đóng</button>
              </div>
            </motion.section>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  )
}
