import { useState, useEffect } from 'react'
import { useAuth } from './hooks/useAuth'
import { useRecommendations } from './hooks/useRecommendations'
import { usePlaylist } from './hooks/usePlaylist'
import { usePersistentState } from './hooks/usePersistentState'
import { useToast } from './hooks/useToast'
import Header from './components/Header'
import PromptInput from './components/PromptInput'
import SongsGrid from './components/SongsGrid'
import PlaylistDialog from './components/PlaylistDialog'
import ToastContainer from './components/Toast'
import AuroraBorealis from './components/AuroraBorealis'
import styles from './App.module.css'
import type { Song } from './types'

interface LastRequest {
  size: number
}

function parseExcluded(raw: string): string[] {
  return raw.split(',').map(s => s.trim()).filter(Boolean)
}

export default function App() {
  const { toasts, addToast, removeToast } = useToast()
  const { authStatus, login, logout } = useAuth(
    (username) => addToast({ message: `Welcome, ${username}! You're connected to Spotify.`, type: 'success' })
  )
  const {
    songs, loading, replacingIdx, error: recError,
    getRecommendations, reshuffle, replaceSong, clearSongs, clearError, reorderSongs,
  } = useRecommendations()
  const { creating, result, error: playlistError, createPlaylist, reset } = usePlaylist()

  const [showDialog, setShowDialog] = useState(false)

  const [prompt, setPrompt]               = usePersistentState<string>('vibio_prompt', '')
  const [lockedArr, setLockedArr]         = usePersistentState<number[]>('vibio_locked', [])
  const [excludedArtists, setExcludedArtists] = usePersistentState<string>('vibio_excluded', '')
  const [dislikedSongs, setDislikedSongs] = usePersistentState<Song[]>('vibio_disliked', [])
  const [lastRequest, setLastRequest]     = usePersistentState<LastRequest | null>('vibio_last_request', null)

  const lockedIndices = new Set(lockedArr)

  const setLockedIndices = (updater: Set<number> | ((prev: Set<number>) => Set<number>)) => {
    if (typeof updater === 'function') {
      setLockedArr(prev => [...updater(new Set(prev))])
    } else {
      setLockedArr([...updater])
    }
  }

  const hasSongs = songs.length > 0
  const showRightPanel = hasSongs || loading

  useEffect(() => {
    if (!result) return
    setShowDialog(false)
    addToast({
      message: `Playlist created — ${result.songsAdded} tracks added${result.songsNotFound > 0 ? `, ${result.songsNotFound} not found` : ''}`,
      type: 'success',
      action: { label: 'Open in Spotify', href: result.playlistUrl },
    })
    reset()
  }, [result]) // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    if (!recError) return
    addToast({ message: recError, type: 'error' })
    clearError()
  }, [recError]) // eslint-disable-line react-hooks/exhaustive-deps

  const handleSubmit = (size: number) => {
    const p = prompt.trim()
    if (p.length < 5) return
    setLastRequest({ size })
    setLockedIndices(new Set())
    getRecommendations(p, size, parseExcluded(excludedArtists))
  }

  const handleMuteArtist = (artist: string) => {
    const current = parseExcluded(excludedArtists)
    const alreadyMuted = current.some(a => a.toLowerCase() === artist.toLowerCase())
    if (alreadyMuted) {
      setExcludedArtists(current.filter(a => a.toLowerCase() !== artist.toLowerCase()).join(', '))
    } else {
      setExcludedArtists(current.length > 0 ? `${excludedArtists}, ${artist}` : artist)
      setLockedIndices(prev => {
        const next = new Set(prev)
        songs.forEach((song, i) => {
          if (song.artist.toLowerCase() === artist.toLowerCase()) next.delete(i)
        })
        return next
      })
    }
  }

  const handleToggleLock = (index: number) => {
    setLockedIndices(prev => {
      const next = new Set(prev)
      next.has(index) ? next.delete(index) : next.add(index)
      return next
    })
  }

  const handleReshuffle = () => {
    if (!songs.length) return
    reshuffle(prompt.trim(), parseExcluded(excludedArtists), songs, lockedIndices, dislikedSongs)
  }

  const handleThumbsDown = (index: number) => {
    const song = songs[index]
    const updated = [...dislikedSongs, song]
    setDislikedSongs(updated)
    setLockedIndices(prev => { const next = new Set(prev); next.delete(index); return next })
    replaceSong(index, prompt.trim(), parseExcluded(excludedArtists), songs, updated)
  }

  const handleReorder = (from: number, to: number) => {
    if (from === to) return
    const lockedBools = Array.from({ length: songs.length }, (_, i) => lockedIndices.has(i))
    const [movedLock] = lockedBools.splice(from, 1)
    lockedBools.splice(to, 0, movedLock)
    setLockedArr(lockedBools.reduce<number[]>((acc, v, i) => (v ? [...acc, i] : acc), []))
    reorderSongs(from, to)
  }

  const handleReset = () => {
    clearSongs()
    setLockedIndices(new Set())
    setLastRequest(null)
    setDislikedSongs([])
  }

  return (
    <div className={styles.app}>
      <AuroraBorealis />
      <Header authStatus={authStatus} onLogin={login} onLogout={logout} onReset={handleReset} />

      <main className={`${styles.main} ${showRightPanel ? styles['main-split'] : ''}`}>

        <div className={showRightPanel ? styles['left-panel'] : undefined}>
          <PromptInput
            prompt={prompt}
            onPromptChange={setPrompt}
            onSubmit={handleSubmit}
            loading={loading}
            compact={showRightPanel}
            excludedArtists={excludedArtists}
            onExcludedArtistsChange={setExcludedArtists}
          />
        </div>

        {showRightPanel && (
          <div className={styles['right-panel']}>
            <SongsGrid
              songs={songs}
              lockedIndices={lockedIndices}
              replacingIdx={replacingIdx}
              onToggleLock={handleToggleLock}
              onReshuffle={handleReshuffle}
              onMuteArtist={handleMuteArtist}
              onThumbsDown={handleThumbsDown}
              onReorder={handleReorder}
              excludedArtistsRaw={excludedArtists}
              loading={loading}
              skeletonCount={lastRequest?.size ?? 15}
              authenticated={authStatus.authenticated}
              onCreatePlaylist={() => setShowDialog(true)}
              onLogin={login}
            />
          </div>
        )}

      </main>

      {showDialog && (
        <PlaylistDialog
          songs={songs}
          creating={creating}
          error={playlistError}
          onSubmit={createPlaylist}
          onClose={() => { setShowDialog(false); reset() }}
          promptHint={prompt}
        />
      )}

      <ToastContainer toasts={toasts} onRemove={removeToast} />
    </div>
  )
}
