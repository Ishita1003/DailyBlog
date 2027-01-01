import { useEffect, useState, type FormEvent } from 'react'
import { ArrowRight, BookOpen, Check, Clock3, Layers3, LogOut, Sparkles } from 'lucide-react'
import { currentUser, listTracks, login, logout, register, type Track, type User } from './api'

type Mode = 'register' | 'login'

export default function App() {
  const [user, setUser] = useState<User | null>(null)
  const [tracks, setTracks] = useState<Track[]>([])
  const [mode, setMode] = useState<Mode>('register')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [message, setMessage] = useState('')

  useEffect(() => {
    currentUser().then(async (signedIn) => {
      setUser(signedIn)
      setTracks(await listTracks())
    }).catch(() => undefined).finally(() => setLoading(false))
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
      const signedIn = await login({ email, password })
      setUser(signedIn)
      setTracks(await listTracks())
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Please try again.')
    } finally {
      setSubmitting(false)
    }
  }

  async function handleLogout() {
    try { await logout() } finally { setUser(null); setTracks([]) }
  }

  if (loading) return <main className="loading-screen">Getting your learning space ready…</main>

  return <div className="app-shell">
    <header className="topbar">
      <a className="brand" href="#home" aria-label="DailyTech home"><span className="brand-mark"><Layers3 size={19} /></span><span>daily<span className="brand-light">tech</span></span></a>
      <div className="topbar-right"><span className="topbar-note"><span className="live-dot" /> A little learning, every day</span>{user && <button className="icon-button" onClick={handleLogout} aria-label="Sign out"><LogOut size={17} /></button>}</div>
    </header>
    <main id="home">
      {!user ? <section className="welcome-layout">
        <div className="welcome-copy">
          <div className="eyebrow"><Sparkles size={14} /> YOUR NEXT SKILL STARTS HERE</div>
          <h1>Small steps.<br /><span>Serious skills.</span></h1>
          <p className="intro">A calmer way to keep growing in tech. Make space for a few focused minutes, and we’ll help you build the habit.</p>
          <div className="promise-list">
            <div><span className="promise-icon"><Clock3 size={16} /></span><span><b>Built for real schedules</b><small>Learning that fits around your day</small></span></div>
            <div><span className="promise-icon"><BookOpen size={16} /></span><span><b>One clear next step</b><small>A simple foundation to get started</small></span></div>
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
            <button className="primary-button" type="submit" disabled={submitting}>{submitting ? 'One moment…' : mode === 'register' ? 'Create my account' : 'Sign in'} <ArrowRight size={17} /></button>
          </form>
          <p className="privacy-note">Your details stay yours. We’ll never sell your information.</p>
        </section>
      </section> : <section className="dashboard">
        <div className="dashboard-heading"><div><div className="eyebrow"><Sparkles size={14} /> YOUR DAILYTECH SPACE</div><h1>Good to have you,<br /><span>{user.displayName}.</span></h1><p className="intro">Your learning journey starts with a strong foundation.</p></div><div className="streak-card"><span className="promise-icon"><BookOpen size={18} /></span><div><b>Foundation 1</b><small>Your first learning track</small></div></div></div>
        <div className="section-heading"><div><span className="section-label">YOUR FIRST PATH</span><h2>Start with the fundamentals</h2></div><span className="step-pill">ONE TRACK</span></div>
        <p className="section-description">This foundation introduces accounts and a starter Software Engineering track. Personalized day-by-day plans arrive in a later milestone.</p>
        <div className="track-grid">{tracks.map((track) => <article className="track-card selected" key={track.slug}><div className="track-icon"><Layers3 size={20} /></div><span className="track-tag">FOUNDATIONS</span><h3>{track.name}</h3><p>{track.description}</p><span className="track-action">Your first learning path <Check size={16} /></span></article>)}</div>
        {tracks.length === 0 && <p className="dashboard-footnote">No learning tracks are available right now.</p>}
      </section>}
    </main>
    <footer className="footer"><span>© 2027 DailyTech</span><span>Made for curious minds <span className="footer-star">✳</span></span></footer>
  </div>
}
