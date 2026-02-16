import SearchBar from '../components/SearchBar'

export default function HomePage() {
  return (
    <div className="flex flex-col items-center justify-center min-h-[60vh] gap-6">
      <h1 className="text-4xl font-bold text-white">SteamTimeManage</h1>
      <p className="text-gray-400 text-lg">
        Track your Steam playtime — daily, weekly, monthly
      </p>
      <SearchBar />
      <div className="text-gray-500 text-sm max-w-md text-center mt-4">
        Enter a Steam ID (e.g. 76561198xxxxx), vanity URL, or full profile link
      </div>
    </div>
  )
}
