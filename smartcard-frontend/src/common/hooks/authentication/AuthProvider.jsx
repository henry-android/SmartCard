import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { authService } from '../../api/services/authService'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    authService.current()
      .then(({ data }) => setUser(data))
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  const login = async (credentials) => {
    const { data } = await authService.login(credentials)
    setUser(data)
    return data
  }

  const loginWithGoogle = useCallback(async (credential) => {
    const { data } = await authService.googleLogin(credential)
    setUser(data)
    return data
  }, [])

  const signup = async (payload) => {
    const { data } = await authService.signup(payload)
    setUser(data)
    return data
  }

  const logout = async () => {
    await authService.logout()
    setUser(null)
  }

  const updateUserProfile = async (payload) => {
    if (!user?.id) return null
    const { data } = await authService.updateProfile(user.id, payload)
    setUser((prev) => (prev ? { ...prev, ...data } : prev))
    return data
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, loginWithGoogle, signup, logout, updateUserProfile }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
