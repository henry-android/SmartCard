import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { motion } from 'framer-motion'
import { Sparkles } from 'lucide-react'
import { authService } from '../../common/api/services/authService'

export default function ForgotPassword() {
  const [email, setEmail] = useState('')
  const [otp, setOtp] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [sent, setSent] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const navigate = useNavigate()

  const requestCode = async (event) => {
    event.preventDefault()
    setLoading(true)
    setError('')
    setMessage('')
    try {
      const { data } = await authService.requestPasswordReset(email.trim())
      setSent(true)
      setMessage(data.message)
    } catch (err) {
      setError(err.response?.data?.message || 'Không thể gửi yêu cầu lúc này.')
    } finally {
      setLoading(false)
    }
  }

  const submitReset = async (event) => {
    event.preventDefault()
    if (newPassword !== confirmPassword) {
      setError('Mật khẩu xác nhận không khớp.')
      return
    }
    setLoading(true)
    setError('')
    setMessage('')
    try {
      const { data } = await authService.resetPassword({ email: email.trim(), otp: otp.trim(), newPassword })
      setMessage(data.message)
      window.setTimeout(() => navigate('/login'), 1200)
    } catch (err) {
      setError(err.response?.data?.message || 'Không thể đặt lại mật khẩu.')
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
          <motion.div className="auth-floating-card" animate={{ y: [0, -8, 0] }} transition={{ duration: 5.5, repeat: Infinity, ease: 'easeInOut' }} aria-hidden="true">
            <span><Sparkles size={14} /> SmartCard</span>
            <strong>Khôi phục quyền truy cập</strong>
          </motion.div>
          <h1>Tiếp tục hành trình học tập.</h1>
          <p>Chúng tôi sẽ gửi mã xác nhận đến email của bạn.</p>
        </div>
        <strong>SmartCard</strong>
      </div>
      <div className="auth-panel">
        <form className="auth-form" onSubmit={sent ? submitReset : requestCode}>
          <h2>Quên mật khẩu</h2>
          {error && <div className="alert error" role="alert">{error}</div>}
          {message && <div className="alert success" role="status">{message}</div>}
          <label>Email tài khoản
            <input type="email" autoComplete="email" value={email} onChange={(event) => setEmail(event.target.value)} required disabled={sent} />
          </label>
          {!sent ? (
            <button className="btn primary full" disabled={loading}>{loading ? 'Đang gửi...' : 'Gửi mã xác nhận'}</button>
          ) : (
            <>
              <label>Mã OTP
                <input inputMode="numeric" autoComplete="one-time-code" value={otp} onChange={(event) => setOtp(event.target.value)} required maxLength={6} pattern="[0-9]{6}" />
              </label>
              <label>Mật khẩu mới
                <input type="password" autoComplete="new-password" value={newPassword} onChange={(event) => setNewPassword(event.target.value)} required minLength={8} />
              </label>
              <label>Xác nhận mật khẩu mới
                <input type="password" autoComplete="new-password" value={confirmPassword} onChange={(event) => setConfirmPassword(event.target.value)} required minLength={8} />
              </label>
              <button className="btn primary full" disabled={loading}>{loading ? 'Đang cập nhật...' : 'Đặt lại mật khẩu'}</button>
              <button className="auth-text-button" type="button" disabled={loading} onClick={() => { setSent(false); setOtp(''); setMessage('') }}>Dùng email khác</button>
            </>
          )}
          <p className="auth-switch"><Link to="/login">Quay lại đăng nhập</Link></p>
        </form>
      </div>
    </section>
  )
}
