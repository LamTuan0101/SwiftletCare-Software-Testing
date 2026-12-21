import { useAlertSession } from './AlertSession'

import { useEffect, useState } from 'react'
import { AlertTriangle, ArrowRight } from 'lucide-react'
import {
  api,
  type AlertRecord,
} from '../services/api'

function formatTime(value: string) {
  return new Date(value).toLocaleString('vi-VN', {
    timeZone: 'Asia/Ho_Chi_Minh',
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

export default function DashboardAlerts({
  zoneId,
  onOpenAlerts,
}: {
  zoneId: number
  onOpenAlerts: () => void
}) {
  const { houseId, revision } = useAlertSession()
  const [alerts, setAlerts] = useState<AlertRecord[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let cancelled = false

    async function load() {
      setLoading(true)
      setError('')

      try {
        if (houseId === '') return
        const result = await api.getAlerts(houseId, {
          zoneId,
          page: 0,
          size: 100,
        })

        if (!cancelled) {
          setAlerts(
            [...result.items].sort(
              (a, b) =>
                Date.parse(b.createdAt) - Date.parse(a.createdAt),
            ),
          )
        }
      } catch (err) {
        if (!cancelled) {
          setError(
            err instanceof Error
              ? err.message
              : 'Không tải được cảnh báo từ Backend.',
          )
        }
      } finally {
        if (!cancelled) setLoading(false)
      }
    }

    void load()

    return () => { cancelled = true }
  }, [houseId, zoneId, revision])

  const unresolved = alerts.filter(
    (alert) => alert.status !== 'RESOLVED',
  )
  const critical = unresolved.filter(
    (alert) => alert.level === 'CRITICAL',
  )
  const recent = unresolved.slice(0, 5)

  return (
    <article className="panel" style={{ padding: 20, marginTop: 20 }}>
      <div className="panel-heading">
        <div>
          <h2>Cảnh báo gần đây</h2>
          <p>Cảnh báo thật từ Backend · Tự đồng bộ mỗi 10 giây</p>
        </div>

        <button
          type="button"
          className="alert-detail-button"
          onClick={onOpenAlerts}
        >
          Mở Alert Center <ArrowRight size={15} />
        </button>
      </div>

      <div className="metrics-grid" style={{ marginBottom: 16 }}>
        <div className="metric-card">
          <div className="metric-label">Chưa xử lý</div>
          <div className="metric-value">{unresolved.length}</div>
        </div>
        <div className="metric-card">
          <div className="metric-label">Nghiêm trọng</div>
          <div className="metric-value">{critical.length}</div>
        </div>
      </div>

      {loading && <p role="status">Đang tải cảnh báo...</p>}

      {error && (
        <p role="alert">
          Không tải được cảnh báo: {error}
        </p>
      )}

      {!loading && !error && recent.length === 0 && (
        <p>Hiện không có cảnh báo chưa xử lý trong khu vực này.</p>
      )}

      <div className="alert-list">
        {recent.map((alert) => (
          <div className="alert-row" key={alert.id}>
            <div
              className={`alert-symbol ${
                alert.level === 'CRITICAL' ? 'critical' : 'warning'
              }`}
            >
              <AlertTriangle size={18} />
            </div>
            <div className="alert-info">
              <strong>
                {alert.level === 'CRITICAL'
                  ? 'Nghiêm trọng'
                  : 'Cảnh báo'}{' '}
                · {alert.message || alert.type}
              </strong>
              <span>
                {alert.status === 'NEW'
                  ? 'Mới'
                  : 'Đang xử lý'}{' '}
                · {formatTime(alert.createdAt)}
              </span>
            </div>
          </div>
        ))}
      </div>

    </article>
  )
}
