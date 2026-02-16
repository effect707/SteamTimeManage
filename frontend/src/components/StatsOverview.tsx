import { useEffect, useState } from 'react'
import { getPeriodStats, type PeriodStats } from '../api/steam'

interface Props {
  steamId: string
}

const periods = [
  { key: 'day', label: 'Today' },
  { key: 'week', label: 'This Week' },
  { key: 'month', label: 'This Month' },
]

export default function StatsOverview({ steamId }: Props) {
  const [stats, setStats] = useState<Record<string, PeriodStats>>({})

  useEffect(() => {
    periods.forEach(({ key }) => {
      getPeriodStats(steamId, key).then((data) =>
        setStats((prev) => ({ ...prev, [key]: data }))
      )
    })
  }, [steamId])

  return (
    <div className="grid grid-cols-3 gap-4">
      {periods.map(({ key, label }) => {
        const s = stats[key]
        return (
          <div key={key} className="bg-gray-800 rounded-lg p-4 text-center">
            <p className="text-gray-400 text-sm mb-1">{label}</p>
            <p className="text-2xl font-bold text-white">
              {s ? `${s.totalHours.toFixed(1)}h` : '—'}
            </p>
            <p className="text-gray-500 text-xs">
              {s ? `${s.totalMinutes} min` : ''}
            </p>
          </div>
        )
      })}
    </div>
  )
}
