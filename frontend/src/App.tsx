import { useState, useEffect } from 'react'
import { Music, Loader2, ExternalLink, LogOut, Sparkles } from 'lucide-react'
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
  const [error, setError] = useState<string | React.ReactNode | null>(null)

  useEffect(() => {
    checkAuthStatus()
    const params = new URLSearchParams(window.location.search)
    if (params.get('login') === 'success') {
      window.history.replaceState({}, '', window.location.pathname)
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
    sessionStorage.setItem('returnUrl', window.location.pathname)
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
        const errorData = await response.json()
        console.error('❌ Error response:', errorData)

        if (response.status === 412) {
          setError(
            <span>
              {errorData.message}{' '}
              <a
                href="https://www.youtube.com"
                target="_blank"
                rel="noopener noreferrer"
                className="underline font-semibold hover:text-yellow-200"
              >
                Create YouTube Channel
              </a>
            </span>
          )
          return
        }
        throw new Error(errorData.message || `Failed to create playlist: ${response.status}`)
      }

      const data: PlaylistResponse = await response.json()
      console.log('✅ Playlist created:', data)
      setPlaylistResult(data)
    } catch (err: any) {
      console.error('💥 Exception:', err)
      setError(err.message || 'Failed to create playlist. Please try again.')
    } finally {
      setCreatingPlaylist(false)
    }
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-600 via-blue-600 to-indigo-700">
      {/* Header */}
      <header className="bg-black/20 backdrop-blur-md border-b border-white/20 shadow-lg">
        <div className="max-w-6xl mx-auto px-4 py-4 flex justify-between items-center">
          <div className="flex items-center gap-3">
            <div className="bg-white/20 p-2 rounded-xl backdrop-blur-sm">
              <Music className="w-7 h-7 text-white" />
            </div>
            <div>
              <h1 className="text-2xl font-bold text-white">MusicAI</h1>
              <p className="text-sm text-white/90">AI-Powered Playlist Generator</p>
            </div>
          </div>

          {authStatus.authenticated ? (
            <div className="flex items-center gap-4">
              <span className="text-white font-medium hidden sm:inline">Hi, {authStatus.username}!</span>
              <button
                onClick={handleLogout}
                className="flex items-center gap-2 px-4 py-2 bg-white/20 hover:bg-white/30 text-white rounded-lg transition-all hover:scale-105 font-medium"
              >
                <LogOut className="w-4 h-4" />
                <span className="hidden sm:inline">Logout</span>
              </button>
            </div>
          ) : (
            <button
              onClick={handleLogin}
              className="px-6 py-2.5 bg-white text-purple-700 font-bold rounded-lg hover:bg-white/95 transition-all hover:scale-105 shadow-lg"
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
          <div className="mb-6 p-4 bg-red-500/90 backdrop-blur-sm border-2 border-red-700 rounded-xl text-white font-semibold shadow-xl">
            <span className="text-xl mr-2">❌</span> {error}
          </div>
        )}

        {/* Prompt Section */}
        <div className="bg-white/95 backdrop-blur-sm rounded-2xl shadow-2xl p-8 mb-8 border border-white/20">
          <h2 className="text-2xl font-bold text-gray-900 mb-2">
            Describe Your Perfect Playlist
          </h2>
          <p className="text-gray-600 text-sm mb-6">
            e.g., "upbeat workout songs", "chill jazz for studying", "90s hip-hop party mix"
          </p>

          <textarea
            value={prompt}
            onChange={(e) => setPrompt(e.target.value)}
            placeholder="Describe the music you want..."
            className="w-full h-32 p-4 border-2 border-gray-300 rounded-xl focus:border-purple-500 focus:ring-4 focus:ring-purple-200 focus:outline-none resize-none transition-all text-gray-800"
            maxLength={500}
          />

          <div className="flex justify-between items-center mt-4">
            <span className="text-sm text-gray-500 font-medium">
              {prompt.length}/500 characters
            </span>

            <button
              onClick={handleGetRecommendations}
              disabled={loading || prompt.length < 5}
              className="px-8 py-3 bg-gradient-to-r from-purple-600 to-blue-600 text-white font-bold rounded-xl hover:shadow-xl transition-all hover:scale-105 disabled:opacity-50 disabled:cursor-not-allowed disabled:hover:scale-100 flex items-center gap-2"
            >
              {loading ? (
                <>
                  <Loader2 className="w-5 h-5 animate-spin" />
                  Getting Recommendations...
                </>
              ) : (
                <>
                  <Sparkles className="w-5 h-5" />
                  Get Recommendations
                </>
              )}
            </button>
          </div>
        </div>

        {/* Songs Display */}
        {songs.length > 0 && (
          <div className="bg-white/95 backdrop-blur-sm rounded-2xl shadow-2xl p-8 mb-8 border border-white/20">
            <div className="flex justify-between items-center mb-6 flex-wrap gap-4">
              <h2 className="text-2xl font-bold text-gray-900">
                Your Recommendations ({songs.length} songs)
              </h2>

              {authStatus.authenticated && (
                <button
                  onClick={() => setShowPlaylistDialog(true)}
                  className="px-6 py-3 bg-gradient-to-r from-red-600 to-red-700 text-white font-bold rounded-xl hover:shadow-xl transition-all hover:scale-105"
                >
                  Create YouTube Playlist
                </button>
              )}
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {songs.map((song, index) => (
                <div
                  key={index}
                  className="group p-5 border-2 border-gray-200 rounded-xl hover:border-purple-400 hover:shadow-md transition-all bg-gradient-to-br from-white to-purple-50/30"
                >
                  <div className="flex items-start gap-3">
                    <div className="bg-purple-100 p-2 rounded-lg group-hover:bg-purple-200 transition-colors">
                      <Music className="w-5 h-5 text-purple-600" />
                    </div>
                    <div className="flex-1 min-w-0">
                      <h3 className="font-bold text-gray-900 group-hover:text-purple-700 transition-colors truncate">
                        {song.title}
                      </h3>
                      <p className="text-gray-600 text-sm truncate">{song.artist}</p>
                    </div>
                  </div>
                </div>
              ))}
            </div>

            {!authStatus.authenticated && (
              <div className="mt-6 p-4 bg-yellow-50 border-2 border-yellow-300 rounded-xl shadow-sm">
                <p className="text-yellow-900">
                  <strong className="font-bold">Login required:</strong> Sign in with Google to create a YouTube playlist from these recommendations.
                </p>
              </div>
            )}
          </div>
        )}

        {/* Playlist Creation Dialog */}
        {showPlaylistDialog && (
          <div className="fixed inset-0 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4 z-50 animate-fadeIn">
            <div className="bg-white rounded-2xl shadow-2xl max-w-md w-full p-8 animate-slideUp">
              {!playlistResult ? (
                <>
                  <h3 className="text-2xl font-bold text-gray-900 mb-6">
                    Create YouTube Playlist
                  </h3>

                  <div className="mb-6">
                    <label className="block text-sm font-bold text-gray-700 mb-2">
                      Playlist Name
                    </label>
                    <input
                      type="text"
                      value={playlistName}
                      onChange={(e) => setPlaylistName(e.target.value)}
                      placeholder="My Awesome Playlist"
                      className="w-full p-3 border-2 border-gray-300 rounded-xl focus:border-purple-500 focus:ring-4 focus:ring-purple-200 focus:outline-none transition-all"
                      autoFocus
                    />
                  </div>

                  <div className="mb-6">
                    <p className="text-sm text-gray-600 bg-gray-50 p-3 rounded-lg">
                      📝 <strong>{songs.length} songs</strong> will be added to your playlist
                    </p>
                  </div>

                  <div className="flex gap-3">
                    <button
                      onClick={() => {
                        setShowPlaylistDialog(false)
                        setPlaylistName('')
                        setError(null)
                      }}
                      className="flex-1 px-4 py-3 border-2 border-gray-300 text-gray-700 font-bold rounded-xl hover:bg-gray-50 transition-all"
                      disabled={creatingPlaylist}
                    >
                      Cancel
                    </button>
                    <button
                      onClick={handleCreatePlaylist}
                      disabled={creatingPlaylist || !playlistName.trim()}
                      className="flex-1 px-4 py-3 bg-gradient-to-r from-green-600 to-green-700 text-white font-bold rounded-xl hover:shadow-xl transition-all disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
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
                  <div className="text-center mb-6">
                    <div className="inline-flex items-center justify-center w-16 h-16 bg-green-100 rounded-full mb-4">
                      <span className="text-4xl">✓</span>
                    </div>
                    <h3 className="text-2xl font-bold text-green-600">
                      Playlist Created!
                    </h3>
                  </div>

                  <div className="mb-6 space-y-3 bg-gray-50 p-4 rounded-xl">
                    <p className="text-gray-800">
                      <strong className="font-bold text-green-600">Songs added:</strong> {playlistResult.songsAdded}
                    </p>
                    {playlistResult.songsNotFound > 0 && (
                      <p className="text-gray-800">
                        <strong className="font-bold text-yellow-600">Songs not found:</strong> {playlistResult.songsNotFound}
                      </p>
                    )}
                  </div>

                  <a
                    href={playlistResult.playlistUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="flex items-center justify-center gap-2 w-full px-4 py-3 bg-gradient-to-r from-red-600 to-red-700 text-white font-bold rounded-xl hover:shadow-xl transition-all hover:scale-105 mb-3"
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
                    className="w-full px-4 py-3 border-2 border-gray-300 text-gray-700 font-bold rounded-xl hover:bg-gray-50 transition-all"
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