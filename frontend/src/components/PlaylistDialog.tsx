import { useState, useEffect, useRef } from 'react'
import { X, Loader2 } from 'lucide-react'
import type { Song } from '../types'
import styles from './PlaylistDialog.module.css'

interface Props {
  songs: Song[]
  creating: boolean
  error: string | null
  onSubmit: (name: string, songs: Song[]) => void
  onClose: () => void
  promptHint?: string
}

function toPlaylistName(prompt: string): string {
  const trimmed = prompt.trim()
  if (!trimmed) return ''
  const capitalized = trimmed.charAt(0).toUpperCase() + trimmed.slice(1)
  return capitalized.length > 50 ? capitalized.slice(0, 47) + '…' : capitalized
}

export default function PlaylistDialog({ songs, creating, error, onSubmit, onClose, promptHint = '' }: Props) {
  const [name, setName] = useState(() => toPlaylistName(promptHint))
  const inputRef = useRef<HTMLInputElement>(null)

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => { if (e.key === 'Escape' && !creating) onClose() }
    document.addEventListener('keydown', onKeyDown)
    return () => document.removeEventListener('keydown', onKeyDown)
  }, [creating, onClose])

  useEffect(() => {
    inputRef.current?.select()
  }, [])

  function handleCreate() {
    if (name.trim()) onSubmit(name, songs)
  }

  function handleKeyDown(e: React.KeyboardEvent<HTMLInputElement>) {
    if (e.key === 'Enter') handleCreate()
  }

  function handleOverlayClick(e: React.MouseEvent<HTMLDivElement>) {
    if (e.target === e.currentTarget) onClose()
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-label="Save to Spotify"
      onClick={handleOverlayClick}
      className={styles.overlay}
    >
      <div className={styles.dialog}>
        <div className={styles.form}>

          <div className={styles['form-header']}>
            <h2 className={styles['form-title']}>Save to Spotify</h2>
            <button onClick={onClose} aria-label="Close dialog" className={styles['close-btn']}>
              <X size={16} />
            </button>
          </div>

          <p className={styles['song-count']}>
            {songs.length} tracks will be added to a new Spotify playlist.
          </p>

          <label htmlFor="playlist-name" className={styles.label}>
            Playlist name
          </label>
          <input
            ref={inputRef}
            id="playlist-name"
            type="text"
            value={name}
            onChange={e => setName(e.target.value)}
            onKeyDown={handleKeyDown}
            placeholder="My Awesome Playlist"
            autoFocus
            className={styles['name-input']}
          />

          {error && <p role="alert" className={styles.error}>{error}</p>}

          <div className={styles['form-actions']}>
            <button onClick={onClose} disabled={creating} className={styles['cancel-btn']}>
              Cancel
            </button>
            <button
              onClick={handleCreate}
              disabled={creating || !name.trim()}
              className={styles['create-btn']}
            >
              {creating ? (
                <>
                  <Loader2 size={13} className={styles.spin} aria-hidden="true" />
                  Creating…
                </>
              ) : (
                'Create playlist'
              )}
            </button>
          </div>

        </div>
      </div>
    </div>
  )
}
