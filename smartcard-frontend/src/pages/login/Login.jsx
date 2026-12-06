import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { motion } from 'framer-motion'
import { Sparkles } from 'lucide-react'
import { useAuth } from '../../common/hooks/authentication/AuthProvider'

export default function Login() {
  const [form, setForm] = useState({ username: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [googleLoading, setGoogleLoading] = useState(false)
  const googleButtonRef = useRef(null)
  const { login, loginWithGoogle } = useAuth()
  const navigate = useNavigate()
  const googleClientId = import.meta.env.VITE_GOOGLE_CLIENT_ID

  useEffect(() => {
    if (!googleClientId || !googleButtonRef.current) return undefined

    let cancelled = false
    const initializeGoogleButton = () => {
      if (cancelled || !window.google?.accounts?.id || !googleButtonRef.current) return

      window.google.accounts.id.initialize({
        client_id: googleClientId,
        callback: async ({ credential }) => {
          setGoogleLoading(true)
          setError('')
          try {
            await loginWithGoogle(credential)
            navigate('/decks')
          } catch (err) {
            setError(err.response?.data?.message || 'Không thể đăng nhập bằng Google.')
          } finally {
            setGoogleLoading(false)
          }
        },
      })
      window.google.accounts.id.renderButton(googleButtonRef.current, {
        theme: 'outline',
        size: 'large',
        shape: 'rectangular',
        text: 'continue_with',
        width: Math.min(360, googleButtonRef.current.clientWidth || 360),
        locale: 'vi',
      })
    }

    let script = document.querySelector('script[data-google-identity]')
    if (!script) {
      script = document.createElement('script')
      script.src = 'https://accounts.google.com/gsi/client'
      script.async = true
      script.defer = true
      script.dataset.googleIdentity = 'true'
      script.addEventListener('load', initializeGoogleButton)
      document.head.appendChild(script)
    } else if (window.google?.accounts?.id) {
      initializeGoogleButton()
    } else {
      script.addEventListener('load', initializeGoogleButton)
    }

    return () => {
      cancelled = true
      script?.removeEventListener('load', initializeGoogleButton)
    }
  }, [googleClientId, loginWithGoogle, navigate])

  const submit = async (event) => {
    event.preventDefault()
    setLoading(true)
    setError('')
    try {
      await login(form)
      navigate('/decks')
    } catch (err) {
      setError(err.response?.data?.message || 'Không thể đăng nhập.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="auth-page">
      <div className="auth-brand">
        <div className="auth-orb auth-orb-1" aria-hidden="true" />
        <div className="auth-orb auth-orb-2" aria-hidden="true" />
        <Link className="auth-home" to="/">‹ Trang chủ</Link>
        <div className="auth-brand-body">
          <motion.div
            className="auth-floating-card"
            animate={{ y: [0, -8, 0], rotate: [-2, 1, -2] }}
            transition={{ duration: 5.5, repeat: Infinity, ease: 'easeInOut' }}
            aria-hidden="true"
          >
            <span><Sparkles size={14} /> Flashcard 3D</span>
            <strong>Ghi nhớ nhanh gấp 2 lần</strong>
          </motion.div>
          <h1>Chinh phục mọi bộ thẻ, học mọi lúc mọi nơi.</h1>
          <p>Cách học hiệu quả nhất. Đăng ký miễn phí ngay!</p>
        </div>
        <strong>SmartCard</strong>
      </div>
      <div className="auth-panel">
        <form className="auth-form" onSubmit={submit}>
          <h2>Đăng nhập</h2>
          {error && <div className="alert error">{error}</div>}
          <label>Tên đăng nhập hoặc email
            <input value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} required />
          </label>
          <label>Mật khẩu
            <input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required />
          </label>
          <p className="auth-forgot"><Link to="/forgot-password">Quên mật khẩu?</Link></p>
          <button className="btn primary full" disabled={loading}>{loading ? 'Đang đăng nhập...' : 'Đăng nhập'}</button>
          {googleClientId && (
            <>
              <div className="auth-divider"><span>hoặc tiếp tục với</span></div>
              <div className="google-login-button" ref={googleButtonRef} aria-label="Đăng nhập bằng Google" />
              {googleLoading && <p className="auth-loading">Đang xác thực Google...</p>}
            </>
          )}
          <p className="auth-switch">Chưa có tài khoản? <Link to="/signup">Đăng ký ngay</Link></p>
        </form>
      </div>
    </section>
  )
}
