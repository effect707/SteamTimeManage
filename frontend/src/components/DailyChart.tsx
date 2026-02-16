import { useEffect, useState } from 'react'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts'
import { getDailyPlaytime, type DailyPlaytime } from '../api/steam'

interface Props {
  steamId: string
}

export default function DailyChart({ steamId }: Props) {
  const [data, setData] = useState<DailyPlaytime[] | null>(null)

  useEffect(() => {
    getDailyPlaytime(steamId)
      .then(setData)
      .catch(() => setData([]))
  }, [steamId])

  if (data === null) {
    return (
      <div className="bg-gray-800 rounded-lg p-4">
        <h3 className="text-lg font-semibold mb-2">Daily Playtime (Last 7 Days)</h3>
        <p className="text-gray-400 text-sm">Loading...</p>
      </div>
    )
  }

  const hasData = data.some((d) => d.totalMinutes > 0)

  const chartData = data.map((d) => ({
    date: d.date.slice(5), // MM-DD
    hours: Number(d.totalHours.toFixed(1)),
  }))

  return (
    <div className="bg-gray-800 rounded-lg p-4">
      <h3 className="text-lg font-semibold mb-4">Daily Playtime (Last 7 Days)</h3>
      {!hasData ? (
        <p className="text-gray-400 text-sm">
          Not enough data yet — accurate daily stats will appear as snapshots are collected over time.
          The scheduler takes snapshots every hour.
        </p>
      ) : (
        <ResponsiveContainer width="100%" height={250}>
          <BarChart data={chartData}>
            <CartesianGrid strokeDasharray="3 3" stroke="#374151" />
            <XAxis dataKey="date" stroke="#9CA3AF" />
            <YAxis stroke="#9CA3AF" unit="h" />
            <Tooltip
              contentStyle={{ backgroundColor: '#1F2937', border: '1px solid #374151', borderRadius: '8px' }}
              labelStyle={{ color: '#F3F4F6' }}
            />
            <Bar dataKey="hours" fill="#3B82F6" radius={[4, 4, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      )}
    </div>
  )
}
