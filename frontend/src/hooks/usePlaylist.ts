import { useState } from 'react'
import type { Song, PlaylistResponse } from '../types'

const API_BASE = import.meta.env.VITE_API_BASE ?? 'http://localhost:8080'

export function usePlaylist() {
  const [creating, setCreating] = useState(false)
  const [result, setResult] = useState<PlaylistResponse | null>(null)
  const [error, setError] = useState<string | null>(null)

  const createPlaylist = async (name: string, songs: Song[]) => {
    setCreating(true)
    setError(null)
    try {
      const res = await fetch(`${API_BASE}/api/playlists`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify({ playlistName: name.trim(), songs }),
      })
      if (!res.ok) {
        if (res.status === 401) throw new Error('Please log in to create a playlist')
        const err = await res.json().catch(() => null)
        throw new Error(err?.errors?.error || err?.message || `Error ${res.status}`)
      }
      const data: PlaylistResponse = await res.json()
      setResult(data)
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to create playlist. Please try again.')
    } finally {
      setCreating(false)
    }
  }

  const reset = () => {
    setResult(null)
    setError(null)
  }

  return { creating, result, error, createPlaylist, reset }
}
