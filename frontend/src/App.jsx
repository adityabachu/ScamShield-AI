import { useState } from 'react'
import { ShieldCheck, ScanSearch, Link2, MessageSquareText, AlertTriangle, CheckCircle2, LockKeyhole, ArrowRight, LoaderCircle, RotateCcw } from 'lucide-react'

const API = import.meta.env.VITE_API_URL || 'https://scamshield-api-bowc.onrender.com'
const examples = [
  'URGENT: Your bank KYC will expire today. Your account will be blocked. Share your OTP immediately to avoid suspension.',
  'Congratulations! You have won a prize. Pay a processing fee now to claim your reward.',
  'Hi, your food delivery is arriving in 20 minutes. Track it in the official app.'
]

export default function App() {
  const [content, setContent] = useState('')
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  async function analyze() {
    if (!content.trim()) { setError('Paste a message or URL to get started.'); return }
    setLoading(true); setError(''); setResult(null)
    try {
      const response = await fetch(`${API}/api/analyze`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ content })
      })
      if (!response.ok) throw new Error('The analysis service could not process this request.')
      setResult(await response.json())
    } catch (e) {
      setError(`${e.message} Make sure the Spring Boot backend is running on port 8080.`)
    } finally { setLoading(false) }
  }

  const riskClass = result?.riskScore >= 60 ? 'high' : result?.riskScore >= 30 ? 'medium' : 'low'

  return <div className="app-shell">
    <header className="topbar">
      <a className="brand" href="#"><span className="brand-icon"><ShieldCheck size={22}/></span><span>ScamShield<span className="brand-ai"> AI</span></span></a>
      <span className="top-note"><span className="live-dot"/> FRAUD DETECTION ASSISTANT</span>
    </header>

    <main>
      <section className="hero">
        <div className="eyebrow"><span/> YOUR DIGITAL SAFETY COMPANION</div>
        <h1>Pause. Check.<br/><span>Stay protected.</span></h1>
        <p className="hero-copy">Not sure if that message is real? Let ScamShield AI check for warning signs before you click, reply or pay.</p>
        <div className="trust-row"><span><LockKeyhole size={15}/> No credentials required</span><span><ScanSearch size={15}/> Explainable checks</span></div>
      </section>

      <section className="workspace">
        <div className="input-panel">
          <div className="panel-heading"><div><div className="step-label">01 / CHECK CONTENT</div><h2>What looks suspicious?</h2></div><span className="input-icon"><MessageSquareText/></span></div>
          <p className="helper">Paste the SMS, WhatsApp message, email text or URL you want to check.</p>
          <textarea value={content} onChange={e => setContent(e.target.value)} placeholder="Paste suspicious message or link here..." maxLength={5000}/>
          <div className="textarea-meta"><span>{content.length}/5000 characters</span><button className="text-button" onClick={() => {setContent('');setResult(null);setError('')}}><RotateCcw size={13}/> Clear</button></div>
          <div className="examples"><span>TRY AN EXAMPLE</span>{examples.map((x,i)=><button key={i} onClick={()=>{setContent(x);setResult(null);setError('')}}>Example {i+1}</button>)}</div>
          <button className="analyze-button" onClick={analyze} disabled={loading || !content.trim()}>{loading ? <><LoaderCircle className="spin" size={18}/> Analyzing...</> : <><ScanSearch size={18}/> Analyze for scams <ArrowRight size={17}/></>}</button>
          {error && <p className="error-text"><AlertTriangle size={15}/>{error}</p>}
          <p className="privacy-note"><LockKeyhole size={13}/> Avoid pasting real OTPs, passwords, account numbers or personal data.</p>
        </div>

        <div className="result-panel">
          {!result ? <div className="empty-state">
            <div className="radar"><div className="radar-ring ring-one"/><div className="radar-ring ring-two"/><div className="radar-core"><ShieldCheck size={34}/></div></div>
            <div className="step-label">02 / YOUR SAFETY REPORT</div><h2>Your report appears here</h2>
            <p>Submit a message to see its risk score, detected warning signs and recommended next steps.</p>
            <div className="empty-points"><span><CheckCircle2 size={15}/> Risk assessment</span><span><CheckCircle2 size={15}/> Scam indicators</span><span><CheckCircle2 size={15}/> Safety guidance</span></div>
          </div> : <div className="report">
            <div className="step-label">02 / ANALYSIS COMPLETE</div>
            <div className={`risk-card ${riskClass}`}>
              <div><span className="risk-caption">ESTIMATED RISK SCORE</span><div className="score-line"><strong>{result.riskScore}</strong><span>/100</span></div><b>{result.verdict}</b></div>
              <div className="score-circle" style={{'--score': `${result.riskScore * 3.6}deg`}}><div>{result.riskScore}<small>RISK</small></div></div>
            </div>
            <div className="category-row"><span>LIKELY CATEGORY</span><b>{result.category}</b></div>
            <p className="summary">{result.summary}</p>
            <div className="report-section"><h3><AlertTriangle size={16}/> Warning signs found</h3>
              {result.indicators.length ? <ul>{result.indicators.map((x,i)=><li key={i}>{x}</li>)}</ul> : <p className="muted">No matching warning patterns were found.</p>}
            </div>
            {result.suspiciousPhrases.length > 0 && <div className="phrase-list"><span>FLAGGED TEXT</span><div>{result.suspiciousPhrases.map((x,i)=><code key={i}>{x}</code>)}</div></div>}
            <div className="report-section advice"><h3><ShieldCheck size={16}/> What you should do</h3><ul>{result.recommendations.map((x,i)=><li key={i}>{x}</li>)}</ul></div>
            <p className="disclaimer">{result.disclaimer}</p>
            <button className="reset-button" onClick={()=>{setResult(null);setContent('')}}><RotateCcw size={15}/> Check another message</button>
          </div>}
        </div>
      </section>

      <section className="how"><div className="step-label">BUILT FOR EVERYONE</div><h2>Safer decisions start with a second look.</h2><div className="how-grid">
        <div><span>01</span><b>Paste</b><p>Share the suspicious text or URL.</p></div><div><span>02</span><b>Analyze</b><p>Check for common fraud patterns.</p></div><div><span>03</span><b>Act safely</b><p>Understand the warning signs and next steps.</p></div>
      </div></section>
    </main>
    <footer><span><ShieldCheck size={17}/> ScamShield AI</span><span>Hackathon prototype · Built to help people pause before they pay.</span></footer>
  </div>
}
