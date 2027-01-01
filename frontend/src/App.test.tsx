import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import App from './App'
import * as api from './api'

vi.mock('./api', () => ({
  currentUser: vi.fn(),
  currentStudyPlan: vi.fn(),
  getLearningProgress: vi.fn(),
  completeLearningLesson: vi.fn(),
  listTracks: vi.fn(),
  login: vi.fn(),
  logout: vi.fn(),
  previewStudyPlan: vi.fn(),
  register: vi.fn(),
  saveStudyPlan: vi.fn(),
}))

const mockedApi = vi.mocked(api)

describe('DailyTech account flow', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mockedApi.currentUser.mockRejectedValue(new Error('Not signed in'))
    mockedApi.currentStudyPlan.mockRejectedValue(new Error('No plan yet'))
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
    mockedApi.listTracks.mockResolvedValue([{
      slug: 'software-engineering',
      name: 'Software Engineering',
      description: 'Build software foundations.',
    }])

    render(<App />)
    fireEvent.change(await screen.findByLabelText('Your name'), { target: { value: 'Learner' } })
    fireEvent.change(screen.getByLabelText('Email address'), { target: { value: 'learner@example.com' } })
    fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'a-long-enough-password' } })
    fireEvent.click(screen.getByRole('button', { name: 'Create my account' }))

    await waitFor(() => expect(mockedApi.register).toHaveBeenCalledOnce())
    expect(await screen.findByRole('heading', { name: /Learner/ })).toBeInTheDocument()
    expect(screen.getByText('Software Engineering')).toBeInTheDocument()
  })

  it('previews the daily schedule, displays a fit warning, and saves the plan', async () => {
    const user = { id: 2, email: 'planner@example.com', displayName: 'Planner' }
    const plan: api.StudyPlan = {
      id: null,
      trackSlug: 'software-engineering',
      trackName: 'Software Engineering',
      startDate: '2027-01-02',
      endDate: '2027-02-01',
      durationMonths: 1,
      dailyStudyMinutes: 15,
      timeZone: 'America/Los_Angeles',
      totalActivities: 1,
      scheduledActivities: 1,
      scheduleComplete: true,
      hasFitWarnings: true,
      warnings: ['One topic takes longer than your daily time.'],
      createdAt: null,
      days: [{
        date: '2027-01-02',
        dayNumber: 1,
        availableMinutes: 15,
        estimatedMinutes: 20,
        fitsAvailableTime: false,
        activities: [{ curriculumItemId: 1, title: 'Foundations of programming', estimatedMinutes: 20, sequenceNumber: 1 }],
      }],
    }
    mockedApi.currentUser.mockResolvedValue(user)
    mockedApi.listTracks.mockResolvedValue([{
      slug: 'software-engineering',
      name: 'Software Engineering',
      description: 'Build software foundations.',
    }])
    mockedApi.previewStudyPlan.mockResolvedValue(plan)
    mockedApi.saveStudyPlan.mockResolvedValue({ ...plan, id: 10, createdAt: '2027-01-01T00:00:00Z' })

    render(<App />)
    fireEvent.click(await screen.findByRole('button', { name: /Choose this track/ }))
    fireEvent.change(screen.getByLabelText('How long would you like to study?'), { target: { value: '1' } })
    fireEvent.change(screen.getByLabelText('Your daily study time'), { target: { value: '15' } })
    fireEvent.click(screen.getByRole('button', { name: /Preview my learning plan/ }))

    expect(await screen.findByRole('heading', { name: 'Day-by-day outline' })).toBeInTheDocument()
    expect(screen.getByRole('alert')).toHaveTextContent('One topic takes longer than your daily time.')
    expect(mockedApi.previewStudyPlan).toHaveBeenCalledWith(expect.objectContaining({
      trackSlug: 'software-engineering',
      durationMonths: 1,
      dailyStudyMinutes: 15,
    }))

    fireEvent.click(screen.getByRole('button', { name: /Save this plan/ }))
    expect(await screen.findByRole('heading', { name: /Your plan/ })).toBeInTheDocument()
    expect(mockedApi.saveStudyPlan).toHaveBeenCalledOnce()
  })

  it('opens the next lesson, records completion, and advances the learner', async () => {
    const user = { id: 3, email: 'learner@example.com', displayName: 'Learner' }
    const lesson: api.LearningLesson = {
      curriculumItemId: 1,
      sequenceNumber: 1,
      title: 'How computers represent data',
      summary: 'Learn bits and bytes.',
      estimatedMinutes: 20,
      introduction: 'Computers represent information with bits.',
      content: 'A bit is a 0 or a 1.\n\nEight bits make a byte.',
      keyTakeaway: 'Bits encode digital data.',
      completedAt: null,
    }
    const nextLesson = { ...lesson, curriculumItemId: 2, sequenceNumber: 2, title: 'The command line essentials' }
    const plan: api.StudyPlan = {
      id: 8,
      trackSlug: 'software-engineering',
      trackName: 'Software Engineering',
      startDate: '2027-01-02',
      endDate: '2027-02-01',
      durationMonths: 1,
      dailyStudyMinutes: 30,
      timeZone: 'UTC',
      totalActivities: 3,
      scheduledActivities: 3,
      scheduleComplete: true,
      hasFitWarnings: false,
      warnings: [],
      createdAt: null,
      days: [],
    }
    mockedApi.currentUser.mockResolvedValue(user)
    mockedApi.listTracks.mockResolvedValue([])
    mockedApi.currentStudyPlan.mockResolvedValue(plan)
    mockedApi.getLearningProgress.mockResolvedValue({ completedLessons: 0, totalLessons: 3, nextLesson: lesson })
    mockedApi.completeLearningLesson.mockResolvedValue({ completedLessons: 1, totalLessons: 3, nextLesson })

    render(<App />)
    fireEvent.click(await screen.findByRole('button', { name: /Start lesson/ }))
    expect(await screen.findByRole('heading', { name: lesson.title })).toBeInTheDocument()
    expect(screen.getByText('A bit is a 0 or a 1.')).toBeInTheDocument()

    fireEvent.click(screen.getByRole('button', { name: /Mark lesson complete/ }))
    expect(await screen.findByRole('heading', { name: nextLesson.title })).toBeInTheDocument()
    expect(mockedApi.completeLearningLesson).toHaveBeenCalledWith(lesson.curriculumItemId)
    expect(screen.getByRole('progressbar', { name: 'Lesson progress' })).toHaveAttribute('aria-valuenow', '1')
  })
})
