import { useState, useEffect } from 'react'
import { Music, Loader2, ExternalLink, LogOut } from 'lucide-react'
import './index.css'

// Types
interface Song {
  title: string
  artist: string
}

interface AuthStatus {
  authenticated: boolean
  username?: string
}

interface RecommendationResponse {
  songs: Song[]
}

interface PlaylistResponse {
  playlistUrl: string
  songsAdded: number
  songsNotFound: number
}

const API_BASE = 'http://localhost:8080'

function App() {
  const [prompt, setPrompt] = useState('')
  const [songs, setSongs] = useState<Song[]>([])
  const [loading, setLoading] = useState(false)
  const [authStatus, setAuthStatus] = useState<AuthStatus>({ authenticated: false })
  const [showPlaylistDialog, setShowPlaylistDialog] = useState(false)
  const [playlistName, setPlaylistName] = useState('')
  const [creatingPlaylist, setCreatingPlaylist] = useState(false)
  const [playlistResult, setPlaylistResult] = useState<PlaylistResponse | null>(null)
  const [error, setError] = useState<string | null>(null)

  // Check auth status on mount
 useEffect(() => {
   checkAuthStatus()

   // Check if redirected from login
   const params = new URLSearchParams(window.location.search)
   if (params.get('login') === 'success') {
     // Clear the URL parameter
     window.history.replaceState({}, '', window.location.pathname)
     // Optionally show a success toast
     console.log('✅ Login successful!')
   }
 }, [])

  const checkAuthStatus = async () => {
    try {
      const response = await fetch(`${API_BASE}/api/auth/status`, {
        credentials: 'include'
      })
      const data = await response.json()
      setAuthStatus(data)
    } catch (err) {
      console.error('Auth check failed:', err)
    }
  }

  const handleGetRecommendations = async () => {
    if (prompt.length < 5 || prompt.length > 500) {
      setError('Prompt must be between 5 and 500 characters')
      return
    }

    setLoading(true)
    setError(null)

    try {
      const response = await fetch(`${API_BASE}/api/recommendations`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify({ prompt })
      })

      if (!response.ok) {
        throw new Error('Failed to get recommendations')
      }

      const data: RecommendationResponse = await response.json()
      setSongs(data.songs)
    } catch (err) {
      setError('Failed to get recommendations. Please try again.')
      console.error(err)
    } finally {
      setLoading(false)
    }
  }

 const handleLogin = () => {
   // Save current state (optional)
   sessionStorage.setItem('returnUrl', window.location.pathname)

   // Redirect to OAuth
   window.location.href = `${API_BASE}/oauth2/authorization/google`
 }

  const handleLogout = () => {
    window.location.href = `${API_BASE}/logout`
  }

const handleCreatePlaylist = async () => {
  console.log('🎵 Creating playlist...', { playlistName, songsCount: songs.length })

  if (!playlistName.trim()) {
    setError('Please enter a playlist name')
    return
  }

  setCreatingPlaylist(true)
  setError(null)

  try {
    console.log('📡 Sending request to:', `${API_BASE}/api/playlists`)
    console.log('📦 Request body:', { playlistName: playlistName.trim(), songs })

    const response = await fetch(`${API_BASE}/api/playlists`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: JSON.stringify({
        playlistName: playlistName.trim(),
        songs
      })
    })

    console.log('📥 Response status:', response.status)

    if (!response.ok) {
      const errorText = await response.text()
      console.error('❌ Error response:', errorText)
      throw new Error(`Failed to create playlist: ${response.status}`)
    }

    const data: PlaylistResponse = await response.json()
    console.log('✅ Playlist created:', data)
    setPlaylistResult(data)
  } catch (err) {
    console.error('💥 Exception:', err)
    setError('Failed to create playlist. Please try again.')
  } finally {
    setCreatingPlaylist(false)
  }
}

  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-600 via-blue-600 to-indigo-700">
      {/* Header */}
      <header className="bg-white/10 backdrop-blur-sm border-b border-white/20">
        <div className="max-w-6xl mx-auto px-4 py-4 flex justify-between items-center">
          <div className="flex items-center gap-3">
            <Music className="w-8 h-8 text-white" />
            <div>
              <h1 className="text-2xl font-bold text-white">MusicAI</h1>
              <p className="text-sm text-white/80">AI-Powered Playlist Generator</p>
            </div>
          </div>

          {authStatus.authenticated ? (
            <div className="flex items-center gap-4">
              <span className="text-white">Hi, {authStatus.username}!</span>
              <button
                onClick={handleLogout}
                className="flex items-center gap-2 px-4 py-2 bg-white/20 hover:bg-white/30 text-white rounded-lg transition"
              >
                <LogOut className="w-4 h-4" />
                Logout
              </button>
            </div>
          ) : (
            <button
              onClick={handleLogin}
              className="px-6 py-2 bg-white text-purple-600 font-semibold rounded-lg hover:bg-white/90 transition"
            >
              Login with Google
            </button>
          )}
        </div>
      </header>

      {/* Main Content */}
      <main className="max-w-6xl mx-auto px-4 py-12">
        {/* Error Display */}
        {error && (
          <div className="mb-6 p-4 bg-red-500 border-2 border-red-700 rounded-lg text-white font-semibold shadow-lg">
            ❌ {error}
          </div>
        )}

        {/* Prompt Section */}
        <div className="bg-white rounded-2xl shadow-2xl p-8 mb-8">
          <h2 className="text-2xl font-bold text-gray-800 mb-4">
            Describe Your Perfect Playlist
          </h2>

          <textarea
            value={prompt}
            onChange={(e) => setPrompt(e.target.value)}
            placeholder="e.g., 'upbeat workout songs', 'chill jazz for studying', '90s hip-hop party mix'"
            className="w-full h-32 p-4 border-2 border-gray-200 rounded-lg focus:border-purple-500 focus:outline-none resize-none"
            maxLength={500}
          />

          <div className="flex justify-between items-center mt-4">
            <span className="text-sm text-gray-500">
              {prompt.length}/500 characters
            </span>

            <button
              onClick={handleGetRecommendations}
              disabled={loading || prompt.length < 5}
              className="px-8 py-3 bg-gradient-to-r from-purple-600 to-blue-600 text-white font-semibold rounded-lg hover:shadow-lg transition disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-2"
            >
              {loading ? (
                <>
                  <Loader2 className="w-5 h-5 animate-spin" />
                  Getting Recommendations...
                </>
              ) : (
                'Get Recommendations'
              )}
            </button>
          </div>
        </div>

        {/* Songs Display */}
        {songs.length > 0 && (
          <div className="bg-white rounded-2xl shadow-2xl p-8 mb-8">
            <div className="flex justify-between items-center mb-6">
              <h2 className="text-2xl font-bold text-gray-800">
                Your Recommendations ({songs.length} songs)
              </h2>

              {authStatus.authenticated && (
                <button
                  onClick={() => setShowPlaylistDialog(true)}
                  className="px-6 py-3 bg-green-600 text-white font-semibold rounded-lg hover:bg-green-700 transition"
                >
                  Create YouTube Playlist
                </button>
              )}
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {songs.map((song, index) => (
                <div
                  key={index}
                  className="p-4 border-2 border-gray-200 rounded-lg hover:border-purple-400 transition"
                >
                  <div className="flex items-start gap-3">
                    <Music className="w-5 h-5 text-purple-600 mt-1" />
                    <div>
                      <h3 className="font-bold text-gray-800">{song.title}</h3>
                      <p className="text-gray-600">{song.artist}</p>
                    </div>
                  </div>
                </div>
              ))}
            </div>

            {!authStatus.authenticated && (
              <div className="mt-6 p-4 bg-yellow-50 border border-yellow-200 rounded-lg">
                <p className="text-yellow-800">
                  <strong>Login required:</strong> Sign in with Google to create a YouTube playlist from these recommendations.
                </p>
              </div>
            )}
          </div>
        )}

        {/* Playlist Creation Dialog */}
        {showPlaylistDialog && (
  <div
    className="fixed inset-0 bg-black/50 flex items-center justify-center p-4"
    style={{ zIndex: 9999 }}
  >
    <div
      className="bg-white rounded-2xl shadow-2xl max-w-md w-full p-8 relative"
      style={{ zIndex: 10000 }}
    >
              {!playlistResult ? (
                <>
                  <h3 className="text-2xl font-bold text-gray-800 mb-4">
                    Create YouTube Playlist
                  </h3>

                  <div className="mb-4">
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                      Playlist Name
                    </label>
                    <input
                      type="text"
                      value={playlistName}
                      onChange={(e) => setPlaylistName(e.target.value)}
                      placeholder="My Awesome Playlist"
                      className="w-full p-3 border-2 border-gray-200 rounded-lg focus:border-purple-500 focus:outline-none"
                    />
                  </div>

                  <div className="mb-6">
                    <p className="text-sm text-gray-600 mb-2">
                      {songs.length} songs will be added to your playlist
                    </p>
                  </div>

                  <div className="flex gap-3">
                    <button
                      onClick={() => {
                        setShowPlaylistDialog(false)
                        setPlaylistName('')
                        setError(null)
                      }}
                      className="flex-1 px-4 py-3 border-2 border-gray-300 text-gray-700 font-semibold rounded-lg hover:bg-gray-50 transition"
                      disabled={creatingPlaylist}
                    >
                      Cancel
                    </button>
                    <button
                      onClick={handleCreatePlaylist}
                      disabled={creatingPlaylist || !playlistName.trim()}
                      className="flex-1 px-4 py-3 bg-green-600 text-white font-semibold rounded-lg hover:bg-green-700 transition disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
                    >
                      {creatingPlaylist ? (
                        <>
                          <Loader2 className="w-5 h-5 animate-spin" />
                          Creating...
                        </>
                      ) : (
                        'Create Playlist'
                      )}
                    </button>
                  </div>
                </>
              ) : (
                <>
                  <h3 className="text-2xl font-bold text-green-600 mb-4">
                    ✓ Playlist Created!
                  </h3>

                  <div className="mb-6 space-y-2">
                    <p className="text-gray-700">
                      <strong>Songs added:</strong> {playlistResult.songsAdded}
                    </p>
                    {playlistResult.songsNotFound > 0 && (
                      <p className="text-yellow-600">
                        <strong>Songs not found:</strong> {playlistResult.songsNotFound}
                      </p>
                    )}
                  </div>

                  <a
                    href={playlistResult.playlistUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="flex items-center justify-center gap-2 w-full px-4 py-3 bg-red-600 text-white font-semibold rounded-lg hover:bg-red-700 transition"
                  >
                    <ExternalLink className="w-5 h-5" />
                    Open in YouTube
                  </a>

                  <button
                    onClick={() => {
                      setShowPlaylistDialog(false)
                      setPlaylistResult(null)
                      setPlaylistName('')
                      setSongs([])
                      setPrompt('')
                    }}
                    className="w-full mt-3 px-4 py-3 border-2 border-gray-300 text-gray-700 font-semibold rounded-lg hover:bg-gray-50 transition"
                  >
                    Create Another Playlist
                  </button>
                </>
              )}
            </div>
          </div>
        )}
      </main>
    </div>
  )
}

export default App
