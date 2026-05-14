import { LogOut } from 'lucide-react'
import type { AuthStatus } from '../types'
import styles from './Header.module.css'

interface Props {
  authStatus: AuthStatus
  onLogin: () => void
  onLogout: () => void
  onReset: () => void
}

export default function Header({ authStatus, onLogin, onLogout, onReset }: Props) {
  return (
    <header className={styles.header}>
      <div className={styles.inner}>

        <button onClick={onReset} className={styles['logo-btn']} aria-label="Go to home">
          <div className={styles['logo-icon']}>
            <AudioBarsIcon />
          </div>
          <span className={styles['logo-name']}>Vibio</span>
        </button>

        {authStatus.authenticated ? (
          <div className={styles.auth}>
            {authStatus.username && (
              <span className={styles.username}>{authStatus.username}</span>
            )}
            <button onClick={onLogout} className={styles['sign-out-btn']}>
              <LogOut size={13} />
              Sign out
            </button>
          </div>
        ) : (
          <button onClick={onLogin} className={styles['spotify-btn']}>
            <SpotifyIcon />
            Login with Spotify
          </button>
        )}

      </div>
    </header>
  )
}

function AudioBarsIcon() {
  return (
    <svg width="20" height="14" viewBox="0 0 20 14" fill="none" aria-hidden="true">
      <defs>
        <linearGradient id="bar-grad" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor="#7C3AED" />
          <stop offset="100%" stopColor="#00D4AA" />
        </linearGradient>
      </defs>
      <rect x="0"    y="6" width="3.5" height="8"  rx="1.75" fill="url(#bar-grad)" />
      <rect x="5.5"  y="0" width="3.5" height="14" rx="1.75" fill="url(#bar-grad)" />
      <rect x="11"   y="3" width="3.5" height="11" rx="1.75" fill="url(#bar-grad)" />
      <rect x="16.5" y="7" width="3.5" height="7"  rx="1.75" fill="url(#bar-grad)" />
    </svg>
  )
}

function SpotifyIcon() {
  return (
    <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
      <path d="M12 0C5.4 0 0 5.4 0 12s5.4 12 12 12 12-5.4 12-12S18.66 0 12 0zm5.521 17.34c-.24.359-.66.48-1.021.24-2.82-1.74-6.36-2.101-10.561-1.141-.418.122-.779-.179-.899-.539-.12-.421.18-.78.54-.9 4.56-1.021 8.52-.6 11.64 1.32.42.18.479.659.301 1.02zm1.44-3.3c-.301.42-.841.6-1.262.3-3.239-1.98-8.159-2.58-11.939-1.38-.479.12-1.02-.12-1.14-.6-.12-.48.12-1.021.6-1.141C9.6 9.9 15 10.561 18.72 12.84c.361.181.54.78.241 1.2zm.12-3.36C15.24 8.4 8.82 8.16 5.16 9.301c-.6.179-1.2-.181-1.38-.721-.18-.601.18-1.2.72-1.381 4.26-1.26 11.28-1.02 15.721 1.621.539.3.719 1.02.419 1.56-.299.421-1.02.599-1.559.3z" />
    </svg>
  )
}
