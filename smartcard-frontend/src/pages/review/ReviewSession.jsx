import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { ArrowLeft, Check, RotateCcw } from 'lucide-react'
import { spacedRepetitionService } from '../../common/api/services/spacedRepetitionService'
import { useAuth } from '../../common/hooks/authentication/AuthProvider'

const ratings = [
  { value: 'AGAIN', label: 'Quên', hint: 'Ôn lại sau 10 phút', className: 'is-again' },
  { value: 'HARD', label: 'Khó', hint: 'Ôn lại ngày mai', className: 'is-hard' },
  { value: 'GOOD', label: 'Đã nhớ', hint: 'Ôn lại sau vài ngày', className: 'is-good' },
  { value: 'EASY', label: 'Dễ', hint: 'Giãn lịch lâu hơn', className: 'is-easy' },
]

export default function ReviewSession() {
  const { user } = useAuth()
  const [cards, setCards] = useState([])
  const [initialCount, setInitialCount] = useState(0)
  const [flipped, setFlipped] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  const loadDueCards = async () => {
    setLoading(true)
    setError('')
    try {
      const { data } = await spacedRepetitionService.getDue()
      const dueCards = Array.isArray(data) ? data : []
      setCards(dueCards)
      setInitialCount(dueCards.length)
      setFlipped(false)
    } catch {
      setError('Không thể tải danh sách thẻ đến hạn. Vui lòng thử lại.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (user) loadDueCards()
    else {
      setCards([])
      setInitialCount(0)
      setFlipped(false)
      setLoading(false)
    }
  }, [user?.id])

  const currentCard = cards[0]
  const completedCount = initialCount - cards.length

  const rateCard = async (rating) => {
    if (!currentCard || saving) return
    setSaving(true)
    setError('')
    try {
      await spacedRepetitionService.submitReview(currentCard.id, rating)
      setCards((remaining) => remaining.slice(1))
      setFlipped(false)
    } catch (requestError) {
      setError(requestError.response?.data?.message || 'Không thể lưu lịch ôn. Vui lòng thử lại.')
    } finally {
      setSaving(false)
    }
  }

  if (!user) {
    return (
      <section className="container page review-page">
        <div className="review-empty-card">
          <h1>Ôn tập theo lịch</h1>
          <p>Đăng nhập để đồng bộ lịch ôn giữa các thiết bị.</p>
          <Link className="btn primary" to="/login">Đăng nhập</Link>
        </div>
      </section>
    )
  }

  return (
    <section className="container page review-page">
      <div className="review-page-header">
        <Link className="back-link" to="/" aria-label="Quay lại trang chủ"><ArrowLeft size={17} /> Trang chủ</Link>
        <div className="review-session-count">
          {initialCount > 0 ? `${completedCount} / ${initialCount} thẻ` : 'Lượt ôn hôm nay'}
        </div>
      </div>

      {loading ? (
        <div className="review-empty-card" role="status">Đang tải thẻ đến hạn...</div>
      ) : error && !currentCard ? (
        <div className="review-empty-card">
          <p className="alert error" role="alert">{error}</p>
          <button type="button" className="btn primary" onClick={loadDueCards}>Thử lại</button>
        </div>
      ) : currentCard ? (
        <div className="review-session-content">
          <div className="review-session-heading">
            <span>{currentCard.deckTitle} · {currentCard.subject || 'Khác'}</span>
            <h1>Đến hạn ôn tập</h1>
            <p>Thử nhớ câu trả lời trước khi lật thẻ.</p>
          </div>

          <button
            type="button"
            className={`scheduled-review-card ${flipped ? 'is-flipped' : ''}`}
            aria-pressed={flipped}
            onClick={() => setFlipped((value) => !value)}
          >
            <span className="scheduled-review-label">{flipped ? 'Đáp án' : 'Thuật ngữ / câu hỏi'}</span>
            <span className="scheduled-review-text">{flipped ? currentCard.definition : currentCard.term}</span>
            <span className="scheduled-review-hint">{flipped ? 'Chạm để xem câu hỏi' : 'Chạm hoặc nhấn Enter để lật thẻ'}</span>
          </button>

          {error && <p className="alert error review-save-error" role="alert">{error}</p>}
          <div className="review-rating-heading">Bạn nhớ thẻ này đến mức nào?</div>
          <div className="review-rating-grid">
            {ratings.map((rating) => (
              <button
                key={rating.value}
                type="button"
                className={`review-rating-button ${rating.className}`}
                disabled={!flipped || saving}
                onClick={() => rateCard(rating.value)}
              >
                <strong>{rating.label}</strong>
                <small>{saving ? 'Đang lưu...' : rating.hint}</small>
              </button>
            ))}
          </div>
          <p className="review-rating-footnote"><RotateCcw size={14} /> Chọn mức độ nhớ để xếp lịch ôn tiếp theo.</p>
        </div>
      ) : (
        <div className="review-empty-card review-complete-card">
          <span className="review-complete-icon"><Check size={24} /></span>
          <h1>{initialCount ? 'Hoàn thành lượt ôn!' : 'Chưa có thẻ đến hạn'}</h1>
          <p>{initialCount ? `Bạn đã ôn xong ${initialCount} thẻ. Lịch tiếp theo đã được cập nhật.` : 'Các thẻ đã lên lịch sẽ xuất hiện ở đây khi đến thời gian ôn.'}</p>
          <Link className="btn primary" to="/decks">Khám phá bộ thẻ</Link>
        </div>
      )}
    </section>
  )
}
