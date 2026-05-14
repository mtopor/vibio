import styles from './AuroraBorealis.module.css'

export default function AuroraBorealis() {
  return (
    <div className={styles.aurora} aria-hidden="true">
      <div className={`${styles.band} ${styles['band-1']}`} />
      <div className={`${styles.band} ${styles['band-2']}`} />
      <div className={`${styles.band} ${styles['band-3']}`} />
      <div className={`${styles.band} ${styles['band-4']}`} />
      <div className={`${styles.band} ${styles['band-5']}`} />
    </div>
  )
}
