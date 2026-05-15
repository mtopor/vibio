import { useMemo, useState } from 'react'
import { Shuffle, Loader2 } from 'lucide-react'
import SongCard from './SongCard'
import type { Song } from '../types'
import styles from './SongsGrid.module.css'

interface Props {
  songs: Song[]
  lockedIndices: Set<number>
  replacingIdx: number | null
  onToggleLock: (index: number) => void
  onReshuffle: () => void
  onMuteArtist: (artist: string) => void
  onThumbsDown: (index: number) => void
  onReorder: (from: number, to: number) => void
  excludedArtistsRaw: string
  authenticated: boolean
  onCreatePlaylist: () => void
  onLogin: () => void
  loading: boolean
  skeletonCount: number
}

export default function SongsGrid({
  songs,
  lockedIndices,
  replacingIdx,
  onToggleLock,
  onReshuffle,
  onMuteArtist,
  onThumbsDown,
  onReorder,
  excludedArtistsRaw,
  authenticated,
  onCreatePlaylist,
  onLogin,
  loading,
  skeletonCount,
}: Props) {
  const lockedCount = lockedIndices.size
  const isGenerating = loading && songs.length === 0
  const isReshuffling = loading && songs.length > 0

  const [draggingIdx, setDraggingIdx] = useState<number | null>(null)
  const [dropIdx, setDropIdx] = useState<number | null>(null)

  const excludedSet = useMemo(
    () => new Set(excludedArtistsRaw.split(',').map(s => s.trim().toLowerCase()).filter(Boolean)),
    [excludedArtistsRaw],
  )

  function handleDragOver(e: React.DragEvent<HTMLLIElement>, index: number) {
    e.preventDefault()
    e.dataTransfer.dropEffect = 'move'
    const rect = e.currentTarget.getBoundingClientRect()
    setDropIdx(e.clientY < rect.top + rect.height / 2 ? index : index + 1)
  }

  function handleDrop(e: React.DragEvent) {
    e.preventDefault()
    if (draggingIdx !== null && dropIdx !== null && draggingIdx !== dropIdx) {
      const to = dropIdx > draggingIdx ? dropIdx - 1 : dropIdx
      onReorder(draggingIdx, to)
    }
    setDraggingIdx(null)
    setDropIdx(null)
  }

  function handleDragEnd() {
    setDraggingIdx(null)
    setDropIdx(null)
  }

  return (
    <section aria-label="Song recommendations" className={styles.container}>

      <div className={styles.header}>
        <div className={styles['track-info']}>
          {isGenerating ? (
            <>
              <span className={styles['track-count']}>Generating…</span>
              <span className={styles['track-label']}>Finding tracks for your vibe</span>
            </>
          ) : (
            <>
              <span className={styles['track-count']}>{songs.length} tracks</span>
              <span className={styles['track-label']}>
                {lockedCount > 0 ? `${lockedCount} locked` : 'AI-curated for your vibe'}
              </span>
            </>
          )}
        </div>

        {!isGenerating && (
          <div className={styles.actions}>
            <button
              onClick={onReshuffle}
              disabled={loading || lockedCount === songs.length}
              className={styles['shuffle-btn']}
              title="Regenerate unlocked tracks"
            >
              {isReshuffling
                ? <Loader2 size={13} className={styles.spin} aria-hidden="true" />
                : <Shuffle size={13} aria-hidden="true" />
              }
              {isReshuffling ? 'Shuffling…' : 'Shuffle'}
            </button>

            {authenticated ? (
              <button onClick={onCreatePlaylist} disabled={loading} className={styles['save-btn']}>
                <SpotifyIcon />
                Save to Spotify
              </button>
            ) : (
              <button onClick={onLogin} className={styles['login-btn']}>
                Log in to save
              </button>
            )}
          </div>
        )}
      </div>

      <ul
        role="list"
        className={`${styles.list} ${isReshuffling ? styles['list-loading'] : ''}`}
        onDragEnd={handleDragEnd}
      >
        {isGenerating
          ? Array.from({ length: skeletonCount }, (_, i) => (
              <li key={i} className={styles['list-item']}>
                <SkeletonRow />
              </li>
            ))
          : songs.flatMap((song, index) => {
              const isDragging = draggingIdx === index
              const items = []

              if (dropIdx === index && !isDragging) {
                items.push(<li key={`drop-${index}`} className={styles['drop-line']} aria-hidden="true" />)
              }

              items.push(
                <li
                  key={`${song.artist}::${song.title}`}
                  className={`${styles['list-item']} ${isDragging ? styles['list-item-dragging'] : ''}`}
                  draggable={!loading && replacingIdx === null}
                  onDragStart={() => setDraggingIdx(index)}
                  onDragOver={e => handleDragOver(e, index)}
                  onDrop={handleDrop}
                >
                  <SongCard
                    song={song}
                    index={index}
                    locked={lockedIndices.has(index)}
                    muted={excludedSet.has(song.artist.toLowerCase())}
                    replacing={replacingIdx === index}
                    onToggleLock={() => onToggleLock(index)}
                    onMute={() => onMuteArtist(song.artist)}
                    onThumbsDown={() => onThumbsDown(index)}
                  />
                </li>
              )

              return items
            })
        }
        {dropIdx === songs.length && draggingIdx !== songs.length - 1 && (
          <li className={styles['drop-line']} aria-hidden="true" />
        )}
      </ul>

    </section>
  )
}

function SkeletonRow() {
  return (
    <div className={styles['skeleton-row']}>
      <div className={`${styles['skeleton-index']} ${styles.shimmer}`} />
      <div className={`${styles['skeleton-art']} ${styles.shimmer}`} />
      <div className={styles['skeleton-info']}>
        <div className={`${styles['skeleton-title']} ${styles.shimmer}`} />
        <div className={`${styles['skeleton-artist']} ${styles.shimmer}`} />
      </div>
    </div>
  )
}

function SpotifyIcon() {
  return (
    <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
      <path d="M12 0C5.4 0 0 5.4 0 12s5.4 12 12 12 12-5.4 12-12S18.66 0 12 0zm5.521 17.34c-.24.359-.66.48-1.021.24-2.82-1.74-6.36-2.101-10.561-1.141-.418.122-.779-.179-.899-.539-.12-.421.18-.78.54-.9 4.56-1.021 8.52-.6 11.64 1.32.42.18.479.659.301 1.02zm1.44-3.3c-.301.42-.841.6-1.262.3-3.239-1.98-8.159-2.58-11.939-1.38-.479.12-1.02-.12-1.14-.6-.12-.48.12-1.021.6-1.141C9.6 9.9 15 10.561 18.72 12.84c.361.181.54.78.241 1.2zm.12-3.36C15.24 8.4 8.82 8.16 5.16 9.301c-.6.179-1.2-.181-1.38-.721-.18-.601.18-1.2.72-1.381 4.26-1.26 11.28-1.02 15.721 1.621.539.3.719 1.02.419 1.56-.299.421-1.02.599-1.559.3z" />
    </svg>
  )
}
