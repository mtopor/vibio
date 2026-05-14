import { Sparkles, Loader2, ArrowRight } from 'lucide-react'
import { usePersistentState } from '../hooks/usePersistentState'
import styles from './PromptInput.module.css'

interface Props {
  prompt: string
  onPromptChange: (value: string) => void
  onSubmit: (size: number) => void
  loading: boolean
  compact?: boolean
  excludedArtists: string
  onExcludedArtistsChange: (value: string) => void
}

const EXAMPLES = [
  '2am driving through neon-lit streets — brooding and cinematic',
  'Sunday morning espresso, no rush — warm ambient and lo-fi',
  'Deep focus coding session — minimal, electronic, no lyrics',
  'Heartbreak that still sounds beautiful — melancholic indie',
  'Pre-match pump-up — aggressive bass, zero mercy',
  'Golden hour on a Greek island rooftop — bossa nova and wine',
  'Nordic forest hike — instrumental, spacious, cathartic',
  '1960s Parisian café — cool jazz and cigarette smoke',
  'Post-breakup rage that slowly turns into acceptance',
  'Falling asleep to rain — soft piano, distant thunder',
] as const

const SIZE_OPTIONS = [
  { label: 'S', value: 5,  title: '5 tracks' },
  { label: 'M', value: 15, title: '15 tracks' },
  { label: 'L', value: 30, title: '30 tracks' },
] as const

type SizeLabel = typeof SIZE_OPTIONS[number]['label']

export default function PromptInput({
  prompt,
  onPromptChange,
  onSubmit,
  loading,
  compact,
  excludedArtists,
  onExcludedArtistsChange,
}: Props) {
  const [size, setSize] = usePersistentState<SizeLabel>('vibio_size', 'M')

  const canSubmit = prompt.trim().length >= 5

  function handleSubmit() {
    if (!canSubmit || loading) return
    const sizeValue = SIZE_OPTIONS.find(o => o.label === size)!.value
    onSubmit(sizeValue)
  }

  function handleKeyDown(e: React.KeyboardEvent<HTMLTextAreaElement>) {
    if (e.key === 'Enter' && (e.metaKey || e.ctrlKey)) handleSubmit()
  }

  const sectionClass = [
    styles.section,
    compact ? styles['section-compact'] : styles['section-hero'],
  ].join(' ')

  return (
    <section className={sectionClass}>

      {!compact && (
        <div className={styles.hero}>
          <div className={styles.badge}>
            <Sparkles size={11} aria-hidden="true" />
            AI-Powered
          </div>
          <h1 className={styles.heading}>
            Your soundtrack,<br />
            <span className={styles['heading-gradient']}>curated by AI</span>
          </h1>
          <p className={styles.description}>
            Describe a mood, moment, or genre — get a personalized playlist in seconds.
          </p>
        </div>
      )}

      <div className={styles.card}>
        <textarea
          value={prompt}
          onChange={e => onPromptChange(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder={`Try "late night jazz", "summer road trip", "rainy day indie"…`}
          maxLength={500}
          aria-label="Describe your playlist"
          className={styles.textarea}
        />
        <div className={styles['card-footer']}>
          <span className={styles['char-count']} aria-live="polite">
            {prompt.length} / 500
          </span>
          <div className={styles['footer-right']}>
            <div className={styles['size-selector']} role="group" aria-label="Playlist size">
              {SIZE_OPTIONS.map(option => (
                <button
                  key={option.label}
                  type="button"
                  title={option.title}
                  onClick={() => setSize(option.label)}
                  className={[
                    styles['size-btn'],
                    size === option.label ? styles['size-btn-active'] : '',
                  ].join(' ')}
                >
                  {option.label}
                </button>
              ))}
            </div>
            <button
              onClick={handleSubmit}
              disabled={loading || !canSubmit}
              className={styles['submit-btn']}
            >
              {loading ? (
                <>
                  <Loader2 size={16} className={styles.spin} aria-hidden="true" />
                  Generating…
                </>
              ) : (
                <>
                  Generate
                  <ArrowRight size={16} aria-hidden="true" />
                </>
              )}
            </button>
          </div>
        </div>
      </div>

      <div className={styles['exclude-row']}>
        <label className={styles['exclude-label']} htmlFor="exclude-artists">
          Exclude artists
        </label>
        <input
          id="exclude-artists"
          type="text"
          value={excludedArtists}
          onChange={e => onExcludedArtistsChange(e.target.value)}
          placeholder="e.g. Drake, Taylor Swift, Ed Sheeran"
          className={styles['exclude-input']}
        />
      </div>

      <div className={`${styles.chips} ${compact ? styles['chips-compact'] : ''}`}>
        {EXAMPLES.map(example => (
          <button
            key={example}
            onClick={() => onPromptChange(example)}
            className={styles.chip}
          >
            {example}
          </button>
        ))}
      </div>

    </section>
  )
}
