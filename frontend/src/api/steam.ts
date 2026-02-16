const BASE = '/api/player'

export interface PlayerProfile {
  steamId: string
  personaName: string
  avatarUrl: string
  profileUrl: string
  totalGames: number
  totalPlaytimeHours: number
}

export interface PeriodStats {
  steamId: string
  period: string
  totalMinutes: number
  totalHours: number
}

export interface GameStats {
  appId: number
  gameName: string
  imgIconUrl: string
  playtimeMinutes: number
  playtimeHours: number
}

export interface DailyPlaytime {
  date: string
  totalMinutes: number
  totalHours: number
}

export async function resolvePlayer(query: string): Promise<string | null> {
  const res = await fetch(`${BASE}/resolve?query=${encodeURIComponent(query)}`)
  if (!res.ok) return null
  const data = await res.json()
  return data.steamId
}

export async function getPlayerProfile(steamId: string): Promise<PlayerProfile> {
  const res = await fetch(`${BASE}/${steamId}`)
  if (!res.ok) throw new Error('Player not found')
  return res.json()
}

export async function getPeriodStats(steamId: string, period: string): Promise<PeriodStats> {
  const res = await fetch(`${BASE}/${steamId}/stats?period=${period}`)
  return res.json()
}

export async function getGames(steamId: string, period: string): Promise<GameStats[]> {
  const res = await fetch(`${BASE}/${steamId}/games?period=${period}`)
  return res.json()
}

export async function getDailyPlaytime(steamId: string): Promise<DailyPlaytime[]> {
  const res = await fetch(`${BASE}/${steamId}/daily`)
  return res.json()
}
