import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getPlayerProfile, type PlayerProfile as PlayerProfileType } from '../api/steam'
import PlayerProfile from '../components/PlayerProfile'
import StatsOverview from '../components/StatsOverview'
import DailyChart from '../components/DailyChart'
import GameList from '../components/GameList'

export default function PlayerPage() {
  const { steamId } = useParams<{ steamId: string }>()
  const [profile, setProfile] = useState<PlayerProfileType | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!steamId) return
    setLoading(true)
    getPlayerProfile(steamId)
      .then(setProfile)
      .catch(() => setError('Failed to load player profile.'))
      .finally(() => setLoading(false))
  }, [steamId])

  if (loading) {
    return <p className="text-center text-gray-400 mt-12">Loading player data...</p>
  }

  if (error || !profile || !steamId) {
    return (
      <div className="text-center mt-12">
        <p className="text-red-400 mb-4">{error || 'Player not found'}</p>
        <Link to="/" className="text-blue-400 hover:underline">Back to search</Link>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <PlayerProfile profile={profile} />
      <StatsOverview steamId={steamId} />
      <DailyChart steamId={steamId} />
      <GameList steamId={steamId} />
    </div>
  )
}
