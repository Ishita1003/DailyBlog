export type User = {
  id: number
  email: string
  displayName: string
}

export type Track = {
  slug: string
  name: string
  description: string
}

export type PlanActivity = {
  curriculumItemId: number
  title: string
  estimatedMinutes: number
  sequenceNumber: number
}

export type PlanDay = {
  date: string
  dayNumber: number
  availableMinutes: number
  estimatedMinutes: number
  fitsAvailableTime: boolean
  activities: PlanActivity[]
}

export type StudyPlan = {
  id: number | null
  trackSlug: string
  trackName: string
  startDate: string
  endDate: string
  durationMonths: number
  dailyStudyMinutes: number
  timeZone: string
  totalActivities: number
  scheduledActivities: number
  scheduleComplete: boolean
  hasFitWarnings: boolean
  warnings: string[]
  createdAt: string | null
  days: PlanDay[]
}

export type StudyPlanInput = {
  trackSlug: string
  durationMonths: number
  dailyStudyMinutes: number
  timeZone: string
  startDate: string
}

export type LearningLesson = {
  curriculumItemId: number
  sequenceNumber: number
  title: string
  summary: string
  estimatedMinutes: number
  introduction: string
  content: string
  keyTakeaway: string
  completedAt: string | null
}

export type LearningProgress = {
  completedLessons: number
  totalLessons: number
  nextLesson: LearningLesson | null
}

async function csrfToken(): Promise<string> {
  const response = await fetch('/api/auth/csrf', { credentials: 'include' })
  if (!response.ok) throw new Error('Could not start a secure session. Please try again.')
  return response.text()
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const response = await fetch(path, {
    ...options,
    credentials: 'include',
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers ?? {}),
    },
  })
  if (!response.ok) {
    const problem = await response.json().catch(() => null) as { detail?: string } | null
    if (response.status === 401) {
      if (problem?.detail) throw new Error(problem.detail)
      if (path === '/api/auth/login') throw new Error('Email or password is incorrect. Check your details or create an account.')
      throw new Error('Your session expired. Please sign in again.')
    }
    throw new Error(problem?.detail ?? 'Something went wrong. Please try again.')
  }
  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

export async function register(input: { email: string; password: string; displayName: string }): Promise<User> {
  const token = await csrfToken()
  return request<User>('/api/auth/register', {
    method: 'POST',
    headers: { 'X-XSRF-TOKEN': token },
    body: JSON.stringify(input),
  })
}

export async function login(input: { email: string; password: string }): Promise<User> {
  const token = await csrfToken()
  return request<User>('/api/auth/login', {
    method: 'POST',
    headers: { 'X-XSRF-TOKEN': token },
    body: JSON.stringify(input),
  })
}

export async function currentUser(): Promise<User> {
  return request<User>('/api/auth/me')
}

export async function listTracks(): Promise<Track[]> {
  return request<Track[]>('/api/tracks')
}

async function postPlan(path: string, input: StudyPlanInput): Promise<StudyPlan> {
  const token = await csrfToken()
  return request<StudyPlan>(path, {
    method: 'POST',
    headers: { 'X-XSRF-TOKEN': token },
    body: JSON.stringify(input),
  })
}

export async function previewStudyPlan(input: StudyPlanInput): Promise<StudyPlan> {
  return postPlan('/api/study-plan/preview', input)
}

export async function saveStudyPlan(input: StudyPlanInput): Promise<StudyPlan> {
  return postPlan('/api/study-plan', input)
}

export async function currentStudyPlan(): Promise<StudyPlan> {
  return request<StudyPlan>('/api/study-plan')
}

export async function getLearningProgress(): Promise<LearningProgress> {
  return request<LearningProgress>('/api/learning')
}

export async function completeLearningLesson(curriculumItemId: number): Promise<LearningProgress> {
  const token = await csrfToken()
  return request<LearningProgress>(`/api/learning/${curriculumItemId}/complete`, {
    method: 'POST',
    headers: { 'X-XSRF-TOKEN': token },
  })
}

export async function logout(): Promise<void> {
  const token = await csrfToken()
  return request<void>('/api/auth/logout', {
    method: 'POST',
    headers: { 'X-XSRF-TOKEN': token },
  })
}
