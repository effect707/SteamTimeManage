import { useEffect, useState } from 'react'
import { getGames, type GameStats } from '../api/steam'

interface Props {
  steamId: string
}

const periods = [
  { key: 'week', label: 'Week' },
  { key: 'month', label: 'Month' },
]

export default function GameList({ steamId }: Props) {
  const [games, setGames] = useState<GameStats[]>([])
  const [period, setPeriod] = useState('week')

  useEffect(() => {
    getGames(steamId, period).then(setGames)
  }, [steamId, period])

  return (
    <div className="bg-gray-800 rounded-lg p-4">
      <div className="flex items-center justify-between mb-4">
        <h3 className="text-lg font-semibold">Games Played</h3>
        <div className="flex gap-1">
          {periods.map(({ key, label }) => (
            <button
              key={key}
              onClick={() => setPeriod(key)}
              className={`px-3 py-1 text-sm rounded ${
                period === key
                  ? 'bg-blue-600 text-white'
                  : 'bg-gray-700 text-gray-300 hover:bg-gray-600'
              }`}
            >
              {label}
            </button>
          ))}
        </div>
      </div>

      {games.length === 0 ? (
        <p className="text-gray-400 text-sm">No games tracked for this period yet.</p>
      ) : (
        <div className="space-y-2">
          {games.map((game) => (
            <div
              key={game.appId}
              className="flex items-center gap-3 p-2 rounded hover:bg-gray-700"
            >
              <img
                src={`https://media.steampowered.com/steamcommunity/public/images/apps/${game.appId}/${game.imgIconUrl}.jpg`}
                alt={game.gameName}
                className="w-8 h-8 rounded"
              />
              <span className="flex-1 text-sm">{game.gameName}</span>
              <span className="text-blue-400 text-sm font-medium">
                {game.playtimeHours.toFixed(1)}h
              </span>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
