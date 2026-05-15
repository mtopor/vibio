import { useState, useEffect, useRef } from 'react'

// Module-level cache so album art isn't re-fetched when a card remounts for the same song
const artCache = new Map<string, string>()
import { Lock, LockOpen, VolumeX, Music, GripVertical, ThumbsDown } from 'lucide-react'
import type { Song } from '../types'
import styles from './SongCard.module.css'

interface Props {
  song: Song
  index: number
  locked: boolean
  muted: boolean
  replacing: boolean
  onToggleLock: () => void
  onMute: () => void
  onThumbsDown: () => void
}

export default function SongCard({ song, index, locked, muted, replacing, onToggleLock, onMute, onThumbsDown }: Props) {
  const cacheKey = `${song.artist}|${song.title}`
  const cached = artCache.get(cacheKey)

  const [artUrl, setArtUrl] = useState<string | null>(cached ?? song.albumArt ?? null)
  const [artLoaded, setArtLoaded] = useState(!!cached)
  const [artFailed, setArtFailed] = useState(false)
  const fetchedRef = useRef(false)

  useEffect(() => {
    if (artUrl || fetchedRef.current) return
    fetchedRef.current = true
    const controller = new AbortController()
    fetch(
      `https://itunes.apple.com/search?term=${encodeURIComponent(`${song.artist} ${song.title}`)}&media=music&entity=song&limit=1`,
      { signal: controller.signal }
    )
      .then(r => r.json())
      .then(data => {
        const url: string | undefined = data.results?.[0]?.artworkUrl100
        if (url) {
          const hires = url.replace('100x100bb', '300x300bb')
          artCache.set(cacheKey, hires)
          setArtUrl(hires)
        } else {
          setArtFailed(true)
        }
      })
      .catch(() => setArtFailed(true))
    return () => controller.abort()
  }, []) // eslint-disable-line react-hooks/exhaustive-deps

  const disabled = replacing

  return (
    <div className={`${styles.row} ${locked ? styles['row-locked'] : ''} ${replacing ? styles['row-replacing'] : ''}`}>

      <div className={styles.grip} aria-hidden="true">
        <GripVertical size={14} />
      </div>

      <span className={styles.index}>{index + 1}</span>

      <div className={styles.art}>
        {artUrl ? (
          <>
            {!artLoaded && <div className={`${styles['art-placeholder']} ${styles.shimmer}`} />}
            <img
              src={artUrl}
              alt=""
              className={styles['art-img']}
              style={{ opacity: artLoaded ? 1 : 0 }}
              onLoad={() => setArtLoaded(true)}
              onError={() => { setArtUrl(null); setArtFailed(true) }}
            />
          </>
        ) : artFailed ? (
          <div className={styles['art-fallback']}>
            <Music size={14} aria-hidden="true" />
          </div>
        ) : (
          <div className={`${styles['art-placeholder']} ${styles.shimmer}`} />
        )}
      </div>

      <div className={styles.info}>
        <p className={styles.title}>{song.title}</p>
        <p className={styles.artist}>{song.artist}</p>
      </div>

      <div className={styles.actions}>
        <button
          onClick={onThumbsDown}
          disabled={disabled || locked}
          className={styles['action-btn']}
          aria-label="Dislike — replace this track"
          title={locked ? 'Unlock before replacing' : 'Replace this track'}
        >
          <ThumbsDown size={13} aria-hidden="true" />
        </button>
        <button
          onClick={onMute}
          disabled={disabled || locked}
          className={`${styles['action-btn']} ${muted ? styles['mute-btn-active'] : ''}`}
          aria-label={muted ? `${song.artist} excluded` : `Exclude ${song.artist}`}
          title={locked ? 'Unlock track before excluding artist' : muted ? `Click to include ${song.artist}` : `Exclude ${song.artist} from results`}
        >
          <VolumeX size={13} aria-hidden="true" />
        </button>
        <button
          onClick={onToggleLock}
          disabled={disabled || muted}
          className={`${styles['action-btn']} ${locked ? styles['lock-btn-active'] : ''}`}
          aria-label={locked ? 'Unlock track' : 'Lock track'}
          title={muted ? 'Cannot lock an excluded artist' : locked ? "Locked — won't be reshuffled" : 'Lock to keep on reshuffle'}
        >
          {locked
            ? <Lock size={13} aria-hidden="true" />
            : <LockOpen size={13} aria-hidden="true" />
          }
        </button>
      </div>

    </div>
  )
}
