import type { PlayerProfile as PlayerProfileType } from '../api/steam'

interface Props {
  profile: PlayerProfileType
}

export default function PlayerProfile({ profile }: Props) {
  return (
    <div className="flex items-center gap-4 bg-gray-800 rounded-lg p-4">
      <img
        src={profile.avatarUrl}
        alt={profile.personaName}
        className="w-16 h-16 rounded-lg"
      />
      <div>
        <h2 className="text-xl font-bold text-white">{profile.personaName}</h2>
        <p className="text-gray-400 text-sm">
          {profile.totalGames} games &middot; {profile.totalPlaytimeHours.toFixed(1)} hours total
        </p>
        <a
          href={profile.profileUrl}
          target="_blank"
          rel="noopener noreferrer"
          className="text-blue-400 text-sm hover:underline"
        >
          Steam Profile
        </a>
      </div>
    </div>
  )
}
