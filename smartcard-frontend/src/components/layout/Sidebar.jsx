import { AnimatePresence, motion } from 'framer-motion'
import {
  BookOpen,
  CalendarClock,
  ChartNoAxesCombined,
  ClipboardCheck,
  Flame,
  House,
  Layers,
  LogOut,
  PanelLeftClose,
  PanelLeftOpen,
  Sparkles,
  UserRound,
  X,
} from 'lucide-react'
import { useMemo } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import { loadStudyStats } from '../../common/utils/studyStats'

const navItems = [
  { to: '/', label: 'Trang chủ', icon: House, end: true },
  { to: '/review', label: 'Ôn tập đến hạn', icon: CalendarClock },
  { to: '/decks', label: 'Bộ thẻ', icon: Layers },
  { to: '/exams', label: 'Kiểm tra', icon: ClipboardCheck },
  { to: '/analytics', label: 'Tiến độ học', icon: ChartNoAxesCombined },
  { to: '/profile', label: 'Tài khoản', icon: UserRound },
]

function Avatar({ user }) {
  const initials = (user?.displayName || user?.username)?.trim()?.charAt(0)?.toUpperCase() || 'U'
  return user?.avatarUrl ? (
    <img className="sidebar-avatar" src={user.avatarUrl} alt="" />
  ) : (
    <span className="sidebar-avatar sidebar-avatar-fallback" aria-hidden="true">{initials}</span>
  )
}

export default function Sidebar({
  user,
  collapsed,
  mobileOpen,
  onToggleCollapsed,
  onCloseMobile,
  onLogout,
}) {
  const navigate = useNavigate()
  const streak = useMemo(() => loadStudyStats(user?.id).streak, [user?.id])
  const isCollapsed = collapsed && !mobileOpen
  const ToggleIcon = isCollapsed ? PanelLeftOpen : PanelLeftClose
  const role = user?.role === 'ADMIN' ? 'Quản trị viên' : 'Người học'

  const handleLogout = async () => {
    onCloseMobile()
    await onLogout()
    navigate('/login')
  }

  return (
    <>
      <AnimatePresence>
        {mobileOpen && (
          <motion.button
            type="button"
            className="sidebar-backdrop"
            aria-label="Đóng menu"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            onClick={onCloseMobile}
          />
        )}
      </AnimatePresence>
      <motion.aside
        className={`app-sidebar ${isCollapsed ? 'is-collapsed' : ''} ${mobileOpen ? 'is-mobile-open' : ''}`}
        animate={{ width: isCollapsed ? 76 : 250 }}
        transition={{ duration: 0.22, ease: 'easeInOut' }}
        aria-label="Thanh điều hướng"
      >
        <div className="sidebar-top">
          <Link className="sidebar-brand" to="/" aria-label="SmartCard - Trang chủ" onClick={onCloseMobile}>
            <span className="sidebar-brand-mark"><Sparkles size={19} /></span>
            <AnimatePresence initial={false}>
              {!isCollapsed && (
                <motion.span
                  className="sidebar-brand-name"
                  initial={{ opacity: 0, width: 0, x: -8 }}
                  animate={{ opacity: 1, width: 'auto', x: 0 }}
                  exit={{ opacity: 0, width: 0, x: -8 }}
                  transition={{ duration: 0.2 }}
                >SmartCard</motion.span>
              )}
            </AnimatePresence>
          </Link>
          <button
            type="button"
            className="sidebar-collapse-button"
            aria-label={isCollapsed ? 'Mở rộng thanh bên' : 'Thu gọn thanh bên'}
            title={isCollapsed ? 'Mở rộng thanh bên' : 'Thu gọn thanh bên'}
            onClick={onToggleCollapsed}
          >
            <ToggleIcon size={18} />
          </button>
          {mobileOpen && (
            <button type="button" className="sidebar-mobile-close" aria-label="Đóng menu" onClick={onCloseMobile}>
              <X size={18} />
            </button>
          )}
        </div>

        <nav className="sidebar-nav" aria-label="Điều hướng chính">
          {navItems.map(({ to, label, icon: Icon, end }) => (
            <NavLink
              key={to}
              to={to}
              end={end}
              title={isCollapsed ? label : undefined}
              aria-label={label}
              className={({ isActive }) => `sidebar-nav-link ${isActive ? 'active' : ''}`}
              onClick={onCloseMobile}
            >
              <Icon size={19} aria-hidden="true" />
              <AnimatePresence initial={false}>
                {!isCollapsed && (
                  <motion.span
                    className="sidebar-nav-label"
                    initial={{ opacity: 0, width: 0, x: -8 }}
                    animate={{ opacity: 1, width: 'auto', x: 0 }}
                    exit={{ opacity: 0, width: 0, x: -8 }}
                    transition={{ duration: 0.2 }}
                  >{label}</motion.span>
                )}
              </AnimatePresence>
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className={`sidebar-streak ${isCollapsed ? 'is-compact' : ''}`} title={`${streak} ngày học liên tiếp`}>
            <Flame size={18} aria-hidden="true" />
            {!isCollapsed && <span>Chuỗi học: <strong>{streak} ngày</strong></span>}
            {isCollapsed && <span className="sidebar-streak-count">{streak}</span>}
          </div>
          {user ? (
            <div className={`sidebar-user ${isCollapsed ? 'is-compact' : ''}`}>
              <Link
                className="sidebar-user-profile"
                to="/profile"
                title={isCollapsed ? `${user.displayName || user.username} · ${role}` : undefined}
                onClick={onCloseMobile}
              >
                <Avatar user={user} />
                {!isCollapsed && (
                  <span className="sidebar-user-text">
                    <strong>{user.displayName || user.username}</strong>
                    <small>{role}</small>
                  </span>
                )}
              </Link>
              <button
                type="button"
                className="sidebar-logout-button"
                title="Đăng xuất"
                aria-label="Đăng xuất"
                onClick={handleLogout}
              >
                <LogOut size={17} />
                {!isCollapsed && <span>Đăng xuất</span>}
              </button>
            </div>
          ) : (
            <Link
              className={`sidebar-guest ${isCollapsed ? 'is-compact' : ''}`}
              to="/login"
              title={isCollapsed ? 'Đăng nhập' : undefined}
              onClick={onCloseMobile}
            >
              <BookOpen size={18} />
              {!isCollapsed && <span>Đăng nhập</span>}
            </Link>
          )}
        </div>
      </motion.aside>
    </>
  )
}
