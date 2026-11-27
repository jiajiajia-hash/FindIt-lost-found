const TOKEN_KEY = 'findit_token'
const USER_KEY = 'findit_user'

function safeParse(value) {
  if (!value) return null
  try {
    return JSON.parse(value)
  } catch {
    return null
  }
}

/**
 * 将“记住登录”的凭据复制一份到当前标签页。
 * sessionStorage 按标签页隔离，避免多个标签页登录不同账号时互相覆盖 Token。
 */
function hydrateSessionFromLocal() {
  if (sessionStorage.getItem(TOKEN_KEY)) return
  const localToken = localStorage.getItem(TOKEN_KEY)
  if (!localToken) return
  sessionStorage.setItem(TOKEN_KEY, localToken)
  const localUser = localStorage.getItem(USER_KEY)
  if (localUser) {
    sessionStorage.setItem(USER_KEY, localUser)
  }
}

export function getStoredToken() {
  hydrateSessionFromLocal()
  return sessionStorage.getItem(TOKEN_KEY) || localStorage.getItem(TOKEN_KEY) || ''
}

export function getStoredUser() {
  hydrateSessionFromLocal()
  const sessionToken = sessionStorage.getItem(TOKEN_KEY)
  if (sessionToken) {
    return safeParse(sessionStorage.getItem(USER_KEY))
  }
  return safeParse(localStorage.getItem(USER_KEY))
}

/**
 * 当前标签页始终保存自己的会话；勾选“保持登录状态”时，
 * 再把最近一次登录凭据写入 localStorage，供新标签页兜底。
 */
export function saveAuth(token, user, remember = true) {
  sessionStorage.setItem(TOKEN_KEY, token)
  sessionStorage.setItem(USER_KEY, JSON.stringify(user))

  if (remember) {
    localStorage.setItem(TOKEN_KEY, token)
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  } else {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }
}

export function updateStoredUser(user) {
  const sessionToken = sessionStorage.getItem(TOKEN_KEY)
  if (sessionToken) {
    sessionStorage.setItem(USER_KEY, JSON.stringify(user))
    // 只更新与当前标签页同一账号的持久化副本，避免覆盖其他标签页登录的账号。
    if (localStorage.getItem(TOKEN_KEY) === sessionToken) {
      localStorage.setItem(USER_KEY, JSON.stringify(user))
    }
    return
  }
  if (localStorage.getItem(TOKEN_KEY)) {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  }
}

export function clearStoredAuth() {
  const sessionToken = sessionStorage.getItem(TOKEN_KEY)
  const localToken = localStorage.getItem(TOKEN_KEY)
  sessionStorage.removeItem(TOKEN_KEY)
  sessionStorage.removeItem(USER_KEY)
  // 不要清除其他标签页刚刚写入的另一账号持久化副本。
  if (!sessionToken || !localToken || sessionToken === localToken) {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }
}
