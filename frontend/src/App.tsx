import { useEffect, useState, type FormEvent } from 'react'
import { ArrowRight, BookOpen, CalendarDays, Check, ChevronRight, Clock3, Layers3, LogOut, Sparkles } from 'lucide-react'
import { completeLearningLesson, currentStudyPlan, currentUser, getLearningProgress, listTracks, login, logout, previewStudyPlan, register, saveStudyPlan, type LearningLesson, type LearningProgress, type StudyPlan, type StudyPlanInput, type Track, type User } from './api'

type Mode = 'login' | 'register'

function localDateInputValue(date = new Date()): string {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export default function App() {
  const [user, setUser] = useState<User | null>(null)
  const [tracks, setTracks] = useState<Track[]>([])
  const [studyPlan, setStudyPlan] = useState<StudyPlan | null>(null)
  const [preview, setPreview] = useState<StudyPlan | null>(null)
  const [learning, setLearning] = useState<LearningProgress | null>(null)
  const [activeLesson, setActiveLesson] = useState<LearningLesson | null>(null)
  const [selectedTrackSlug, setSelectedTrackSlug] = useState('')
  const [durationMonths, setDurationMonths] = useState(2)
  const [dailyStudyMinutes, setDailyStudyMinutes] = useState(30)
  const [startDate, setStartDate] = useState(() => localDateInputValue())
  const [mode, setMode] = useState<Mode>('register')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [planning, setPlanning] = useState(false)
  const [completingLesson, setCompletingLesson] = useState(false)
  const [message, setMessage] = useState('')

  useEffect(() => {
    currentUser()
      .then(async (signedInUser) => {
        setUser(signedInUser)
        const [availableTracks, savedPlan] = await Promise.all([
          listTracks(),
          currentStudyPlan().catch(() => null),
        ])
        setTracks(availableTracks)
        if (savedPlan) {
          setStudyPlan(savedPlan)
          setSelectedTrackSlug(savedPlan.trackSlug)
          setDurationMonths(savedPlan.durationMonths)
          setDailyStudyMinutes(savedPlan.dailyStudyMinutes)
          setStartDate(savedPlan.startDate)
          setLearning(await getLearningProgress().catch(() => null))
        }
      })
      .catch(() => undefined)
      .finally(() => setLoading(false))
  }, [])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setMessage('')
    setSubmitting(true)
    const form = new FormData(event.currentTarget)
    const email = String(form.get('email') ?? '')
    const password = String(form.get('password') ?? '')
    const displayName = String(form.get('displayName') ?? '')
    try {
      if (mode === 'register') await register({ email, password, displayName })
      const signedInUser = await login({ email, password })
      setUser(signedInUser)
      const [availableTracks, savedPlan] = await Promise.all([
        listTracks(),
        currentStudyPlan().catch(() => null),
      ])
      setTracks(availableTracks)
      if (savedPlan) setStudyPlan(savedPlan)
      if (savedPlan) setLearning(await getLearningProgress().catch(() => null))
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Please try again.')
    } finally {
      setSubmitting(false)
    }
  }

  async function handleLogout() {
    try {
      await logout()
    } finally {
      setUser(null)
      setTracks([])
      setStudyPlan(null)
      setPreview(null)
      setLearning(null)
      setActiveLesson(null)
    }
  }

  function makePlanInput(): StudyPlanInput {
    return {
      trackSlug: selectedTrackSlug,
      durationMonths,
      dailyStudyMinutes,
      timeZone: Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC',
      startDate,
    }
  }

  async function handlePreview() {
    setPlanning(true)
    setMessage('')
    try {
      setPreview(await previewStudyPlan(makePlanInput()))
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Could not build that preview.')
    } finally {
      setPlanning(false)
    }
  }

  async function handleSavePlan() {
    setPlanning(true)
    setMessage('')
    try {
      const savedPlan = await saveStudyPlan(makePlanInput())
      setStudyPlan(savedPlan)
      setLearning(await getLearningProgress())
      setPreview(null)
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Could not save your plan.')
    } finally {
      setPlanning(false)
    }
  }

  function editPlan() {
    setStudyPlan(null)
    setPreview(null)
    setMessage('')
  }

  async function handleCompleteLesson() {
    if (!activeLesson) return
    setCompletingLesson(true)
    setMessage('')
    try {
      const progress = await completeLearningLesson(activeLesson.curriculumItemId)
      setLearning(progress)
      setActiveLesson(progress.completedLessons >= progress.totalLessons ? null : progress.nextLesson)
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Could not save your lesson progress.')
    } finally {
      setCompletingLesson(false)
    }
  }

  if (loading) return <main className="loading-screen">Getting your learning space ready…</main>

  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="brand" href="#home" aria-label="DailyTech home">
          <span className="brand-mark"><Layers3 size={19} strokeWidth={2.2} /></span>
          <span>daily<span className="brand-light">tech</span></span>
        </a>
        <div className="topbar-right">
          <span className="topbar-note"><span className="live-dot" /> A little learning, every day</span>
          {user && <button className="icon-button" onClick={handleLogout} aria-label="Sign out"><LogOut size={17} /></button>}
        </div>
      </header>

      <main id="home">
        {!user ? (
          <section className="welcome-layout">
            <div className="welcome-copy">
              <div className="eyebrow"><Sparkles size={14} /> YOUR NEXT SKILL STARTS HERE</div>
              <h1>Small steps.<br /><span>Serious skills.</span></h1>
              <p className="intro">A calmer way to keep growing in tech. Make space for a few focused minutes, and we’ll help you build the habit.</p>
              <div className="promise-list">
                <div><span className="promise-icon"><Clock3 size={16} /></span><span><b>Built for real schedules</b><small>Learning that fits around your day</small></span></div>
                <div><span className="promise-icon"><BookOpen size={16} /></span><span><b>One clear next step</b><small>No more wondering what to study</small></span></div>
                <div><span className="promise-icon"><Check size={16} /></span><span><b>Your progress, made visible</b><small>Steady progress beats cramming</small></span></div>
              </div>
              <div className="quote-card"><span className="quote-mark">“</span><p>Consistency is a superpower. Start with one good day.</p><span className="quote-caption">THE DAILYTECH WAY</span></div>
            </div>

            <section className="auth-card" aria-label={mode === 'register' ? 'Create your account' : 'Sign in'}>
              <div className="card-kicker">YOUR LEARNING, ON YOUR TERMS</div>
              <h2>{mode === 'register' ? 'Create your space' : 'Welcome back'}</h2>
              <p className="card-subtitle">{mode === 'register' ? 'Start with a free account. Your next chapter is one step away.' : 'Pick up right where your curiosity left off.'}</p>
              <div className="mode-switch" role="tablist" aria-label="Account options">
                <button role="tab" aria-selected={mode === 'register'} className={mode === 'register' ? 'active' : ''} onClick={() => { setMode('register'); setMessage('') }}>Create account</button>
                <button role="tab" aria-selected={mode === 'login'} className={mode === 'login' ? 'active' : ''} onClick={() => { setMode('login'); setMessage('') }}>Sign in</button>
              </div>
              <form onSubmit={handleSubmit} className="auth-form">
                {mode === 'register' && <label>Your name<input name="displayName" autoComplete="name" placeholder="How should we call you?" required maxLength={80} /></label>}
                <label>Email address<input name="email" type="email" autoComplete="email" placeholder="you@example.com" required maxLength={320} /></label>
                <label>Password<input name="password" type="password" autoComplete={mode === 'register' ? 'new-password' : 'current-password'} placeholder="At least 10 characters" required minLength={mode === 'register' ? 10 : 1} maxLength={72} /></label>
                {message && <p className="form-error" role="alert">{message}</p>}
                <button className="primary-button" type="submit" disabled={submitting}>
                  {submitting ? 'One moment…' : mode === 'register' ? 'Create my account' : 'Sign in'} <ArrowRight size={17} />
                </button>
              </form>
              <p className="privacy-note">Your details stay yours. We’ll never sell your information.</p>
            </section>
          </section>
        ) : (
          <section className="dashboard">
            <div className="dashboard-heading">
              <div><div className="eyebrow"><Sparkles size={14} /> YOUR DAILYTECH SPACE</div><h1>{studyPlan ? <>Your plan,<br /><span>{user.displayName}.</span></> : <>Good to have you,<br /><span>{user.displayName}.</span></>}</h1><p className="intro">{studyPlan ? 'A steady path, shaped around the time you have.' : 'Choose one path and we’ll shape a learning schedule around your day.'}</p></div>
              <div className="streak-card"><span className="streak-icon"><CalendarDays size={18} /></span><div><b>{studyPlan ? `${studyPlan.durationMonths} month plan` : 'A plan that fits'}</b><small>{studyPlan ? `${studyPlan.dailyStudyMinutes} focused minutes a day` : 'A clear next step, every day'}</small></div></div>
            </div>
            {studyPlan ? (
              <>
                {learning && <section className="learning-panel" aria-label="Your lessons">
                  <div className="learning-panel-heading">
                    <div><span className="section-label">QUEST 1 · LEARN</span><h2>Your next lesson</h2></div>
                    <span className="progress-count">{learning.completedLessons} / {learning.totalLessons} cleared</span>
                  </div>
                  <div className="learning-progress" role="progressbar" aria-label="Lesson progress" aria-valuemin={0} aria-valuemax={learning.totalLessons} aria-valuenow={learning.completedLessons}>
                    <span style={{ width: `${learning.totalLessons ? learning.completedLessons / learning.totalLessons * 100 : 0}%` }} />
                  </div>
                  {activeLesson ? <article className="lesson-card">
                    <div className="lesson-meta"><span>LESSON {activeLesson.sequenceNumber}</span><span><Clock3 size={13} /> {activeLesson.estimatedMinutes} min</span></div>
                    <h3>{activeLesson.title}</h3>
                    <p className="lesson-introduction">{activeLesson.introduction}</p>
                    <div className="lesson-content">{activeLesson.content.split(/\n{2,}/).map((paragraph, index) => <p key={index}>{paragraph}</p>)}</div>
                    <div className="lesson-takeaway"><b>POWER-UP TAKEAWAY</b><span>{activeLesson.keyTakeaway}</span></div>
                    {message && <p className="form-error" role="alert">{message}</p>}
                    <div className="lesson-actions"><button className="secondary-button" onClick={() => setActiveLesson(null)}>Back to plan</button><button className="primary-button" onClick={handleCompleteLesson} disabled={completingLesson}>{completingLesson ? 'Saving progress…' : 'Mark lesson complete'} <Check size={16} /></button></div>
                  </article> : learning.nextLesson ? <div className="next-lesson-card">
                    <span className="next-lesson-icon"><BookOpen size={19} /></span><div><b>{learning.nextLesson.title}</b><small>{learning.nextLesson.estimatedMinutes} min · lesson {learning.nextLesson.sequenceNumber}</small></div>
                    <button className="primary-button" onClick={() => { setActiveLesson(learning.nextLesson); setMessage('') }}>Start lesson <ArrowRight size={16} /></button>
                  </div> : <p className="all-lessons-complete"><Sparkles size={16} /> Quest complete! You cleared every lesson in this plan.</p>}
                </section>}
                <PlanOverview plan={studyPlan} onEdit={editPlan} />
              </>
            ) : (
              <>
                <div className="section-heading"><div><span className="section-label">STEP 1 · CHOOSE YOUR PATH</span><h2>Start with Software Engineering</h2></div><span className="step-pill">ONE TRACK</span></div>
                <p className="section-description">This starter version has one curriculum. More tracks will be added in a later milestone.</p>
                <div className="track-grid">
                  {tracks.map((track) => <article className={`track-card ${selectedTrackSlug === track.slug ? 'selected' : ''}`} key={track.slug}>
                    <div className="track-icon"><Layers3 size={20} /></div><span className="track-tag">FOUNDATIONS</span>
                    <h3>{track.name}</h3><p>{track.description}</p>
                    <button className="track-action" onClick={() => { setSelectedTrackSlug(track.slug); setPreview(null); setMessage('') }} aria-pressed={selectedTrackSlug === track.slug}>{selectedTrackSlug === track.slug ? 'Selected' : 'Choose this track'} <ChevronRight size={16} /></button>
                  </article>)}
                </div>
                {selectedTrackSlug && <section className="plan-setup" aria-label="Study schedule settings">
                  <div className="section-heading"><div><span className="section-label">STEP 2 · MAKE IT YOURS</span><h2>Set a comfortable pace</h2></div><span className="step-pill">YOUR SCHEDULE</span></div>
                  <div className="schedule-fields">
                    <label>How long would you like to study?
                      <select value={durationMonths} onChange={(event) => { setDurationMonths(Number(event.target.value)); setPreview(null) }}>
                        {[1, 2, 3, 4, 6, 9, 12].map((months) => <option key={months} value={months}>{months} {months === 1 ? 'month' : 'months'}</option>)}
                      </select>
                    </label>
                    <label>Your daily study time
                      <select value={dailyStudyMinutes} onChange={(event) => { setDailyStudyMinutes(Number(event.target.value)); setPreview(null) }}>
                        {[15, 20, 30, 45, 60, 90].map((minutes) => <option key={minutes} value={minutes}>{minutes} minutes a day</option>)}
                      </select>
                    </label>
                    <label>When would you like to begin?
                      <input type="date" value={startDate} min={localDateInputValue()} onChange={(event) => { setStartDate(event.target.value); setPreview(null) }} />
                    </label>
                  </div>
                  <p className="timezone-note"><Clock3 size={14} /> Schedule dates use your device time zone: {Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC'}</p>
                  {message && <p className="form-error" role="alert">{message}</p>}
                  <button className="primary-button preview-button" onClick={handlePreview} disabled={planning || !startDate}>{planning ? 'Building your schedule…' : 'Preview my learning plan'} <ArrowRight size={17} /></button>
                  {preview && <PlanOverview plan={preview} onEdit={() => setPreview(null)} previewMode onSave={handleSavePlan} saving={planning} />}
                </section>}
                {!selectedTrackSlug && <p className="dashboard-footnote">Choose the Software Engineering track to set your duration and daily study time.</p>}
              </>
            )}
          </section>
        )}
      </main>
      <footer className="footer"><span>© 2027 DailyTech</span><span>Made for curious minds <span className="footer-star">✳</span></span></footer>
    </div>
  )
}

type PlanOverviewProps = {
  plan: StudyPlan
  onEdit: () => void
  previewMode?: boolean
  onSave?: () => void
  saving?: boolean
}

function PlanOverview({ plan, onEdit, previewMode = false, onSave, saving = false }: PlanOverviewProps) {
  return (
    <section className="plan-overview" aria-label={previewMode ? 'Study plan preview' : 'Saved study plan'}>
      <div className="plan-summary-row">
        <div>
          <span className="section-label">{previewMode ? 'YOUR PLAN PREVIEW' : 'YOUR LEARNING PLAN'}</span>
          <h2>{plan.trackName}</h2>
          <p>{new Date(`${plan.startDate}T12:00:00`).toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric' })} – {new Date(`${plan.endDate}T12:00:00`).toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric' })} <span>·</span> {plan.dailyStudyMinutes} min/day</p>
        </div>
        <div className={`completion-badge ${plan.scheduleComplete && !plan.hasFitWarnings ? 'good' : 'warning'}`}>
          {plan.scheduleComplete ? <Check size={15} /> : <Clock3 size={15} />}
          {plan.scheduledActivities} / {plan.totalActivities} topics scheduled
        </div>
      </div>
      {plan.warnings.length > 0 && <div className="plan-warning" role="alert"><span>!</span><div><b>Let’s make this fit your time</b><ul>{plan.warnings.map((warning) => <li key={warning}>{warning}</li>)}</ul></div></div>}
      {plan.warnings.length === 0 && <p className="plan-success"><Check size={15} /> Everything fits within the time you set. Your learning order is ready.</p>}
      <div className="day-list-heading"><h3>Day-by-day outline</h3><span>{plan.days.length} study days shown</span></div>
      <div className="day-list">
        {plan.days.map((day) => <article className={`day-card ${day.fitsAvailableTime ? '' : 'over-limit'}`} key={day.date}>
          <div className="day-date"><b>Day {day.dayNumber}</b><span>{new Date(`${day.date}T12:00:00`).toLocaleDateString(undefined, { weekday: 'short', month: 'short', day: 'numeric' })}</span></div>
          <div className="day-activities">{day.activities.map((activity) => <div className="day-activity" key={activity.curriculumItemId}><span>{activity.title}</span><small>{activity.estimatedMinutes} min</small></div>)}</div>
          <div className={`day-total ${day.fitsAvailableTime ? '' : 'over-limit'}`}>{day.estimatedMinutes}<small> / {day.availableMinutes} min</small></div>
        </article>)}
        {plan.days.length === 0 && <p className="dashboard-footnote">No topics could be placed in this plan yet.</p>}
      </div>
      <div className="plan-actions">
        <button className="secondary-button" onClick={onEdit}>{previewMode ? 'Adjust schedule' : 'Change my plan'}</button>
        {previewMode && onSave && <button className="primary-button save-plan-button" onClick={onSave} disabled={saving}>{saving ? 'Saving…' : 'Save this plan'} <Check size={16} /></button>}
      </div>
    </section>
  )
}
