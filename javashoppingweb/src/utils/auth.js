const TOKEN_KEY = 'javashopping_token'
const PROFILE_KEY = 'javashopping_profile'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function getProfile() {
  const rawProfile = localStorage.getItem(PROFILE_KEY)
  if (!rawProfile) {
    return null
  }
  try {
    return JSON.parse(rawProfile)
  } catch {
    localStorage.removeItem(PROFILE_KEY)
    return null
  }
}

export function setProfile(profile) {
  localStorage.setItem(PROFILE_KEY, JSON.stringify(profile))
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(PROFILE_KEY)
}

export function hasToken() {
  return Boolean(getToken())
}

export function isAdminProfile(profile = getProfile()) {
  return Boolean(profile?.roles?.some((item) => item.roleCode === 'ADMIN'))
}
