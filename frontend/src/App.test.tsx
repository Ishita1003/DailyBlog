import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App'
import * as api from './api'

vi.mock('./api', () => ({ currentUser: vi.fn(), listTracks: vi.fn(), login: vi.fn(), logout: vi.fn(), register: vi.fn() }))
const mockedApi = vi.mocked(api)

describe('DailyTech foundation UI', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mockedApi.currentUser.mockRejectedValue(new Error('Not signed in'))
  })

  it('shows the account form and lets a visitor switch to sign in', async () => {
    render(<App />)
    expect(await screen.findByRole('heading', { name: 'Create your space' })).toBeInTheDocument()
    fireEvent.click(screen.getByRole('tab', { name: 'Sign in' }))
    expect(screen.getByRole('heading', { name: 'Welcome back' })).toBeInTheDocument()
    expect(screen.queryByLabelText('Your name')).not.toBeInTheDocument()
  })

  it('registers then signs in and displays the seeded track', async () => {
    mockedApi.register.mockResolvedValue({ id: 1, email: 'learner@example.com', displayName: 'Learner' })
    mockedApi.login.mockResolvedValue({ id: 1, email: 'learner@example.com', displayName: 'Learner' })
    mockedApi.listTracks.mockResolvedValue([{ slug: 'software-engineering', name: 'Software Engineering', description: 'Build software foundations.' }])
    render(<App />)
    fireEvent.change(await screen.findByLabelText('Your name'), { target: { value: 'Learner' } })
    fireEvent.change(screen.getByLabelText('Email address'), { target: { value: 'learner@example.com' } })
    fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'a-long-enough-password' } })
    fireEvent.click(screen.getByRole('button', { name: 'Create my account' }))
    await waitFor(() => expect(mockedApi.register).toHaveBeenCalledOnce())
    expect(await screen.findByText('Software Engineering')).toBeInTheDocument()
  })
})
