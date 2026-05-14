import { useState, useEffect } from 'react'
import type { AuthStatus } from '../types'

const API_BASE = import.meta.env.VITE_API_BASE ?? 'http://localhost:8080'

export function useAuth(onLoginSuccess?: (username: string) => void) {
  const [authStatus, setAuthStatus] = useState<AuthStatus>({ authenticated: false })

  useEffect(() => {
    const params = new URLSearchParams(window.location.search)
    const justLoggedIn = params.get('login') === 'success'
    if (justLoggedIn) {
      window.history.replaceState({}, '', window.location.pathname)
    }
    checkAuthStatus(justLoggedIn)
  }, []) // eslint-disable-line react-hooks/exhaustive-deps

  const checkAuthStatus = async (justLoggedIn = false) => {
    try {
      const res = await fetch(`${API_BASE}/api/auth/status`, { credentials: 'include' })
      const data = await res.json()
      setAuthStatus(data)
      if (justLoggedIn && data.authenticated && onLoginSuccess) {
        onLoginSuccess(data.username ?? 'there')
      }
    } catch {
      // stay unauthenticated
    }
  }

  const login = () => {
    window.location.href = `${API_BASE}/oauth2/authorization/spotify`
  }

  const logout = () => {
    window.location.href = `${API_BASE}/logout`
  }

  return { authStatus, login, logout }
}
