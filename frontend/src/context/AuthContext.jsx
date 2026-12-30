import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { TOKEN_KEY, USER_KEY } from '../api/client';
import { authApi, notificationApi } from '../api/services';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem(TOKEN_KEY));
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem(USER_KEY);
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [unreadCount, setUnreadCount] = useState(0);

  const persistAuth = useCallback((authResponse) => {
    localStorage.setItem(TOKEN_KEY, authResponse.token);
    localStorage.setItem(USER_KEY, JSON.stringify(authResponse.user));
    setToken(authResponse.token);
    setUser(authResponse.user);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    setToken(null);
    setUser(null);
    setUnreadCount(0);
  }, []);

  const login = useCallback(async (credentials) => {
    const res = await authApi.login(credentials);
    persistAuth(res);
    return res;
  }, [persistAuth]);

  const register = useCallback(async (payload) => {
    const res = await authApi.register(payload);
    persistAuth(res);
    return res;
  }, [persistAuth]);

  const refreshUnread = useCallback(async () => {
    if (!localStorage.getItem(TOKEN_KEY)) return;
    try {
      const data = await notificationApi.unreadCount();
      setUnreadCount(data.unreadCount || 0);
    } catch {
      // Ignore transient errors while notification service warms up
    }
  }, []);

  useEffect(() => {
    const onUnauthorized = () => logout();
    window.addEventListener('estatehub:unauthorized', onUnauthorized);
    return () => window.removeEventListener('estatehub:unauthorized', onUnauthorized);
  }, [logout]);

  useEffect(() => {
    if (!token) return;
    refreshUnread();
    const timer = setInterval(refreshUnread, 20000);
    return () => clearInterval(timer);
  }, [token, refreshUnread]);

  const value = {
    token,
    user,
    isAuthenticated: Boolean(token && user),
    isAdmin: user?.role === 'ADMIN',
    isAgent: user?.role === 'AGENT',
    isCustomer: user?.role === 'CUSTOMER',
    unreadCount,
    refreshUnread,
    login,
    register,
    logout,
    setUser,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
