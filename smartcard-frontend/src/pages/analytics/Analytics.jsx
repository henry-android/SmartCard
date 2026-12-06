import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { Activity, ArrowRight, BookOpen, CalendarDays, CheckCircle2, Flame, Layers, Target } from 'lucide-react'
import { useAuth } from '../../common/hooks/authentication/AuthProvider'
import { deckService } from '../../common/api/services/deckService'
import { spacedRepetitionService } from '../../common/api/services/spacedRepetitionService'
import { loadStudyStats } from '../../common/utils/studyStats'

const GOAL_PREFIX = 'smartcard_weekly_goal_'

function dayKey(date) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

function getLastSevenDays() {
  return Array.from({ length: 7 }, (_, index) => {
    const date = new Date()
    date.setHours(12, 0, 0, 0)
    date.setDate(date.getDate() - (6 - index))
    return { key: dayKey(date), label: new Intl.DateTimeFormat('vi-VN', { weekday: 'short' }).format(date) }
  })
}

function getGoal(userId) {
  try {
    return Number(localStorage.getItem(`${GOAL_PREFIX}${userId}`)) || 100
  } catch {
    return 100
  }
}

export default function Analytics() {
  const { user } = useAuth()
  const [stats, setStats] = useState(() => loadStudyStats(user?.id))
  const [dueCount, setDueCount] = useState(null)
  const [decks, setDecks] = useState([])
  const [goal, setGoal] = useState(() => getGoal(user?.id))
  const [goalDraft, setGoalDraft] = useState(() => String(getGoal(user?.id)))
  const [error, setError] = useState('')
  const days = useMemo(getLastSevenDays, [])

  useEffect(() => {
    setStats(loadStudyStats(user?.id))
    setGoal(getGoal(user?.id))
    setGoalDraft(String(getGoal(user?.id)))
    let cancelled = false
    Promise.all([
      spacedRepetitionService.getDueCount().catch(() => null),
      deckService.getAll().catch(() => ({ data: [] })),
    ]).then(([dueResponse, deckResponse]) => {
      if (cancelled) return
      setDueCount(dueResponse?.data?.count ?? null)
      const allDecks = Array.isArray(deckResponse.data) ? deckResponse.data : []
      setDecks(allDecks.filter((deck) => deck.user?.id === user?.id || deck.createdBy === user?.username))
      if (!dueResponse) setError('Không tải được số thẻ đến hạn. Các chỉ số học trên thiết bị vẫn hiển thị bình thường.')
    })
    return () => { cancelled = true }
  }, [user?.id, user?.username])

  const weeklyReviews = days.map((day) => ({ ...day, count: Number(stats.reviewsByDay?.[day.key] || 0) }))
  const weekTotal = weeklyReviews.reduce((sum, day) => sum + day.count, 0)
  const knownCards = Object.values(stats.cardStatusesByDeck || {}).reduce(
    (total, statuses) => total + Object.values(statuses || {}).filter((status) => status === 'known').length,
    0,
  )
  const maxDaily = Math.max(1, ...weeklyReviews.map((day) => day.count))
  const goalProgress = Math.min(100, Math.round((weekTotal / Math.max(1, goal)) * 100))

  const saveGoal = (event) => {
    event.preventDefault()
    const nextGoal = Math.max(1, Math.min(2000, Number(goalDraft) || 100))
    setGoal(nextGoal)
    setGoalDraft(String(nextGoal))
    try { localStorage.setItem(`${GOAL_PREFIX}${user?.id}`, String(nextGoal)) } catch { /* Keep the in-memory goal. */ }
  }

  if (!user) {
    return <section className="container page empty"><h2>Đăng nhập để xem tiến độ học</h2><Link className="btn primary" to="/login">Đăng nhập</Link></section>
  }

  return (
    <section className="container page analytics-page">
      <div className="page-header analytics-header">
        <div><p className="eyebrow dark">HÀNH TRÌNH CỦA BẠN</p><h1>Tiến độ học tập</h1><p>Theo dõi nỗ lực và chọn bước học tiếp theo.</p></div>
        <Link className="btn primary" to="/review">Ôn thẻ đến hạn <ArrowRight size={16} /></Link>
      </div>

      {error && <p className="analytics-notice" role="status">{error}</p>}

      <div className="analytics-metrics">
        <article className="analytics-metric"><span className="analytics-icon is-purple"><Flame size={20} /></span><div><small>Chuỗi học hiện tại</small><strong>{stats.streak || 0} ngày</strong><span>Học đều mỗi ngày</span></div></article>
        <article className="analytics-metric"><span className="analytics-icon is-blue"><Activity size={20} /></span><div><small>Lượt ôn trong 7 ngày</small><strong>{weekTotal}</strong><span>{stats.totalReviewed || 0} lượt ghi nhận trên thiết bị</span></div></article>
        <article className="analytics-metric"><span className="analytics-icon is-green"><CheckCircle2 size={20} /></span><div><small>Thẻ đã đánh dấu nhớ</small><strong>{knownCards}</strong><span>Trong trạng thái thẻ hiện tại</span></div></article>
        <article className="analytics-metric"><span className="analytics-icon is-orange"><CalendarDays size={20} /></span><div><small>Thẻ đến hạn hôm nay</small><strong>{dueCount === null ? '—' : dueCount}</strong><span>{dueCount === null ? 'Chưa tải được dữ liệu' : 'Ôn để giữ nhịp học'}</span></div></article>
      </div>

      <div className="analytics-grid">
        <article className="analytics-panel activity-panel">
          <div className="analytics-panel-heading"><div><h2>Hoạt động 7 ngày</h2><p>Số lượt đánh giá thẻ mỗi ngày trên thiết bị này</p></div><span className="analytics-total">{weekTotal} lượt</span></div>
          <div className="activity-chart" role="img" aria-label={`Biểu đồ hoạt động 7 ngày, tổng ${weekTotal} lượt ôn`}>
            {weeklyReviews.map((day) => (
              <div className="activity-day" key={day.key}>
                <span className="activity-count">{day.count || ''}</span>
                <div className="activity-track"><span style={{ height: `${Math.max(day.count ? 10 : 3, (day.count / maxDaily) * 100)}%` }} /></div>
                <small>{day.label}</small>
              </div>
            ))}
          </div>
          <p className="analytics-footnote">Lịch sử theo ngày bắt đầu được ghi nhận từ phiên bản dashboard này; dữ liệu cũ chỉ có tổng số lượt.</p>
        </article>

        <article className="analytics-panel goal-panel">
          <div className="goal-heading"><span className="analytics-icon is-purple"><Target size={20} /></span><div><h2>Mục tiêu tuần</h2><p>Mỗi lượt đánh giá một thẻ được tính là một lượt ôn.</p></div></div>
          <div className="goal-progress-copy"><strong>{weekTotal} / {goal}</strong><span>{goalProgress}%</span></div>
          <div className="goal-progress-track"><span style={{ width: `${goalProgress}%` }} /></div>
          <form className="goal-form" onSubmit={saveGoal}><label htmlFor="weekly-goal">Đặt mục tiêu lượt ôn</label><div><input id="weekly-goal" type="number" min="1" max="2000" value={goalDraft} onChange={(event) => setGoalDraft(event.target.value)} /><button className="btn ghost" type="submit">Cập nhật</button></div></form>
        </article>
      </div>

      <article className="analytics-panel analytics-decks-panel">
        <div className="analytics-panel-heading"><div><h2>Bộ thẻ của bạn</h2><p>Bắt đầu một phiên học để tiếp tục tích lũy tiến độ.</p></div><Link className="analytics-inline-link" to="/decks">Xem tất cả <ArrowRight size={15} /></Link></div>
        {decks.length ? <div className="analytics-deck-list">{decks.slice(0, 4).map((deck) => <Link to={`/decks/${deck.id}`} key={deck.id}><span className="analytics-icon is-blue"><Layers size={18} /></span><span><strong>{deck.title}</strong><small>{deck.subject || 'Bộ thẻ'}</small></span><BookOpen size={17} /></Link>)}</div> : <p className="analytics-empty">Chưa tìm thấy bộ thẻ của bạn. <Link to="/decks">Khám phá bộ thẻ</Link></p>}
      </article>

      <p className="analytics-data-note">Chuỗi học và hoạt động theo ngày được lưu trên trình duyệt hiện tại, chưa đồng bộ giữa các thiết bị. Số thẻ đến hạn lấy từ tài khoản của bạn.</p>
    </section>
  )
}
