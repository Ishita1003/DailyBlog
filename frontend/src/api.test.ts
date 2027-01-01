import { afterEach, describe, expect, it, vi } from 'vitest'
import { currentUser, login } from './api'

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('API authentication errors', () => {
  it('shows the server sign-in explanation for invalid credentials', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(new Response('csrf-token', { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ detail: 'Email or password is incorrect.' }), {
        status: 401,
        headers: { 'Content-Type': 'application/problem+json' },
      }))
    vi.stubGlobal('fetch', fetchMock)

    await expect(login({ email: 'learner@example.com', password: 'bad-password' }))
      .rejects.toThrow('Email or password is incorrect.')
  })

  it('keeps expired-session messaging for a protected endpoint', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response('', { status: 401 })))

    await expect(currentUser()).rejects.toThrow('Your session expired. Please sign in again.')
  })
})
