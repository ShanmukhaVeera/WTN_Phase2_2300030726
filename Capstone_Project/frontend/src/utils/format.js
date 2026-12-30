export const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8088').replace(/\/$/, '');

export const PROPERTY_TYPES = ['APARTMENT', 'VILLA', 'HOUSE', 'PLOT', 'COMMERCIAL', 'STUDIO'];
export const LISTING_TYPES = ['SALE', 'RENT'];
export const PROPERTY_STATUSES = ['AVAILABLE', 'UNDER_OFFER', 'RENTED', 'SOLD', 'INACTIVE'];
export const FURNISHING_OPTIONS = ['UNFURNISHED', 'SEMI_FURNISHED', 'FURNISHED'];
export const TIME_SLOTS = [
  '09:00 AM - 10:00 AM',
  '10:00 AM - 11:00 AM',
  '11:30 AM - 12:30 PM',
  '02:00 PM - 03:00 PM',
  '04:00 PM - 05:00 PM',
  '05:30 PM - 06:30 PM',
];

export const FALLBACK_IMAGE =
  'data:image/svg+xml;charset=UTF-8,' +
  encodeURIComponent(
    `<svg xmlns="http://www.w3.org/2000/svg" width="800" height="520" viewBox="0 0 800 520">
      <rect width="800" height="520" fill="#e8f1ec"/>
      <path d="M260 320 L400 200 L540 320 V400 H260 Z" fill="#1b4332" opacity="0.2"/>
      <rect x="368" y="325" width="64" height="75" fill="#1b4332" opacity="0.35"/>
      <text x="400" y="450" text-anchor="middle" font-family="sans-serif" font-size="22" fill="#1b4332" font-weight="600">EstateHub Property</text>
    </svg>`
  );

export function resolveImageUrl(url) {
  if (!url) return FALLBACK_IMAGE;
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
    return url;
  }
  return `${API_BASE_URL}${url.startsWith('/') ? '' : '/'}${url}`;
}

export function formatINR(value, listingType) {
  const num = Number(value || 0);
  if (listingType === 'RENT') {
    return `₹${num.toLocaleString('en-IN')}`;
  }
  if (num >= 10000000) {
    return `₹${(num / 10000000).toFixed(2).replace(/\.00$/, '')} Cr`;
  }
  if (num >= 100000) {
    return `₹${(num / 100000).toFixed(2).replace(/\.00$/, '')} L`;
  }
  return `₹${num.toLocaleString('en-IN')}`;
}

export function formatDate(value) {
  if (!value) return '—';
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);
  return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

export function formatDateTime(value) {
  if (!value) return '—';
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);
  return d.toLocaleString('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit',
  });
}

export function prettyLabel(value) {
  if (!value) return '';
  return String(value)
    .toLowerCase()
    .split('_')
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(' ');
}

export function extractErrorMessage(err, fallback = 'Something went wrong. Please try again.') {
  const data = err?.response?.data;
  if (data?.validationErrors && typeof data.validationErrors === 'object') {
    const first = Object.values(data.validationErrors)[0];
    if (first) return String(first);
  }
  if (data?.message) return data.message;
  if (err?.message === 'Network Error') {
    return 'Cannot reach API Gateway at ' + API_BASE_URL + '. Make sure backend microservices are running.';
  }
  return fallback;
}
