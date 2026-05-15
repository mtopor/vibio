import type { Song } from '../types'
import { usePersistentState } from './usePersistentState'
import { useRef, useState } from 'react'
import { API_BASE } from '../config'

async function fetchRecommendations(
  prompt: string,
  size: number,
  excludedArtists: string[],
  contextSongs: Song[],
  dislikedSongs: Song[] = [],
  signal?: AbortSignal,
): Promise<Song[]> {
  const res = await fetch(`${API_BASE}/api/recommendations`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    credentials: 'include',
    signal,
    body: JSON.stringify({ prompt, size, excludedArtists, lockedSongs: contextSongs, dislikedSongs }),
  })
  if (!res.ok) {
    if (res.status === 429) {
      const retryAfter = res.headers.get('Retry-After')
      const seconds = retryAfter ? parseInt(retryAfter, 10) : null
      throw new Error(seconds
        ? `Too many requests — try again in ${seconds}s`
        : 'Too many requests — please wait a moment'
      )
    }
    throw new Error('Failed to get recommendations')
  }
  const data = await res.json()
  return data.songs as Song[]
}

export function useRecommendations() {
  const [songs, setSongs] = usePersistentState<Song[]>('vibio_songs', [])
  const [loading, setLoading] = useState(false)
  const [replacingIdx, setReplacingIdx] = useState<number | null>(null)
  const [error, setError] = useState<string | null>(null)

  // Cancels any in-flight generate/reshuffle if the user fires another one
  const abortRef = useRef<AbortController | null>(null)

  const getRecommendations = async (
    prompt: string,
    size: number,
    excludedArtists: string[],
  ) => {
    abortRef.current?.abort()
    abortRef.current = new AbortController()
    setLoading(true)
    setError(null)
    try {
      const newSongs = await fetchRecommendations(prompt, size, excludedArtists, [], [], abortRef.current.signal)
      setSongs(newSongs)
    } catch (err) {
      if (err instanceof Error && err.name === 'AbortError') return
      setError(err instanceof Error ? err.message : 'Could not get recommendations. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const reshuffle = async (
    prompt: string,
    excludedArtists: string[],
    currentSongs: Song[],
    lockedIndices: Set<number>,
    dislikedSongs: Song[],
  ) => {
    abortRef.current?.abort()
    abortRef.current = new AbortController()
    const needed = currentSongs.length - lockedIndices.size

    setLoading(true)
    setError(null)
    try {
      const newSongs = await fetchRecommendations(
        prompt, needed, excludedArtists, currentSongs, dislikedSongs, abortRef.current.signal,
      )

      const result: Song[] = []
      let newIdx = 0
      for (let i = 0; i < currentSongs.length; i++) {
        if (lockedIndices.has(i)) {
          result.push(currentSongs[i])
        } else if (newIdx < newSongs.length) {
          result.push(newSongs[newIdx++])
        }
      }
      setSongs(result)
    } catch (err) {
      if (err instanceof Error && err.name === 'AbortError') return
      setError(err instanceof Error ? err.message : 'Could not reshuffle. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const replaceSong = async (
    index: number,
    prompt: string,
    excludedArtists: string[],
    currentSongs: Song[],
    dislikedSongs: Song[],
  ) => {
    setReplacingIdx(index)
    setError(null)
    try {
      // Pass all current songs + all disliked as context — backend avoids every one of them
      const context = [
        ...currentSongs,
        ...dislikedSongs.filter(d => !currentSongs.some(s => s.title === d.title && s.artist === d.artist)),
      ]
      const newSongs = await fetchRecommendations(prompt, 1, excludedArtists, context, dislikedSongs)
      if (newSongs.length > 0) {
        setSongs(prev => prev.map((s, i) => i === index ? newSongs[0] : s))
      }
    } catch {
      setError('Could not replace track. Please try again.')
    } finally {
      setReplacingIdx(null)
    }
  }

  const clearSongs = () => setSongs([])
  const clearError = () => setError(null)

  const reorderSongs = (from: number, to: number) => {
    setSongs(prev => {
      const next = [...prev]
      const [moved] = next.splice(from, 1)
      next.splice(to, 0, moved)
      return next
    })
  }

  return { songs, loading, replacingIdx, error, getRecommendations, reshuffle, replaceSong, clearSongs, clearError, reorderSongs }
}
