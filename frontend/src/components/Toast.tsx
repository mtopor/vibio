import { X, Check, AlertCircle, ExternalLink } from 'lucide-react'
import type { Toast } from '../hooks/useToast'
import styles from './Toast.module.css'

interface Props {
  toasts: Toast[]
  onRemove: (id: string) => void
}

export default function ToastContainer({ toasts, onRemove }: Props) {
  if (toasts.length === 0) return null
  return (
    <div className={styles.container}>
      {toasts.map(toast => (
        <div key={toast.id} className={`${styles.toast} ${styles[`toast-${toast.type}`]}`}>
          <div className={`${styles.icon} ${styles[`icon-${toast.type}`]}`}>
            {toast.type === 'success'
              ? <Check size={11} strokeWidth={2.5} />
              : <AlertCircle size={11} strokeWidth={2.5} />
            }
          </div>
          <span className={styles.message}>{toast.message}</span>
          {toast.action && (
            <a
              href={toast.action.href}
              target="_blank"
              rel="noopener noreferrer"
              className={styles.action}
            >
              {toast.action.label}
              <ExternalLink size={10} />
            </a>
          )}
          <button onClick={() => onRemove(toast.id)} className={styles.dismiss} aria-label="Dismiss">
            <X size={13} />
          </button>
        </div>
      ))}
    </div>
  )
}
