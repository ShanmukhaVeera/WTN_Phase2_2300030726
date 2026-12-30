import { prettyLabel } from '../utils/format';

const COLOR_MAP = {
  AVAILABLE: 'badge-green',
  CONFIRMED: 'badge-green',
  COMPLETED: 'badge-green',
  ACTIVE: 'badge-green',
  RESPONDED: 'badge-blue',
  RESCHEDULED: 'badge-blue',
  PENDING: 'badge-amber',
  OPEN: 'badge-amber',
  UNDER_OFFER: 'badge-amber',
  RENTED: 'badge-primary',
  SOLD: 'badge-accent',
  CANCELLED: 'badge-red',
  INACTIVE: 'badge-red',
  CLOSED: 'badge-neutral',
};

export default function StatusBadge({ status }) {
  const cls = COLOR_MAP[String(status || '').toUpperCase()] || 'badge-neutral';
  return <span className={`badge ${cls}`}>{prettyLabel(status)}</span>;
}
