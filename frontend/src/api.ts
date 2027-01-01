export type User = { id: number; email: string; displayName: string }
export type Track = { slug: string; name: string; description: string }
type Problem = { detail?: string }

async function csrfToken(): Promise<string> {
  const response = await fetch('/api/auth/csrf', { credentials: 'include' })
  if (!response.ok) throw new Error('Could not start a secure session. Please try again.')
  return response.text()
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const response = await fetch(path, { ...options, credentials: 'include', headers: { 'Content-Type': 'application/json', ...(options.headers ?? {}) } })
  if (!response.ok) {
    const problem = await response.json().catch(() => null) as Problem | null
    if (response.status === 401) throw new Error('Your session expired or your sign-in details were incorrect.')
    throw new Error(problem?.detail ?? 'Something went wrong. Please try again.')
  }
  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

export async function register(input: { email: string; password: string; displayName: string }): Promise<User> {
  const token = await csrfToken()
  return request('/api/auth/register', { method: 'POST', headers: { 'X-XSRF-TOKEN': token }, body: JSON.stringify(input) })
}
export async function login(input: { email: string; password: string }): Promise<User> {
  const token = await csrfToken()
  return request('/api/auth/login', { method: 'POST', headers: { 'X-XSRF-TOKEN': token }, body: JSON.stringify(input) })
}
export async function currentUser(): Promise<User> { return request('/api/auth/me') }
export async function listTracks(): Promise<Track[]> { return request('/api/tracks') }
export async function logout(): Promise<void> {
  const token = await csrfToken()
  return request('/api/auth/logout', { method: 'POST', headers: { 'X-XSRF-TOKEN': token } })
}
