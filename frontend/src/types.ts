export interface Song {
  title: string
  artist: string
  albumArt?: string
}

export interface AuthStatus {
  authenticated: boolean
  username?: string
}

export interface PlaylistResponse {
  playlistId: string
  playlistUrl: string
  songsAdded: number
  songsNotFound: number
}
