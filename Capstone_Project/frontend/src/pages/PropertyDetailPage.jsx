import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  BadgeCheck,
  Bath,
  BedDouble,
  CalendarClock,
  Car,
  Compass,
  Layers,
  Mail,
  MapPin,
  Maximize2,
  MessageSquareMore,
  Phone,
  Sofa,
} from 'lucide-react';
import { enquiryApi, propertyApi, visitApi } from '../api/services';
import StatusBadge from '../components/StatusBadge';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import {
  FALLBACK_IMAGE,
  TIME_SLOTS,
  extractErrorMessage,
  formatINR,
  prettyLabel,
  resolveImageUrl,
} from '../utils/format';

export default function PropertyDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, isAuthenticated, refreshUnread } = useAuth();
  const { showToast } = useToast();

  const [property, setProperty] = useState(null);
  const [loading, setLoading] = useState(true);
  const [activeImage, setActiveImage] = useState(0);
  const [activeAction, setActiveAction] = useState('visit');

  // Enquiry form state
  const [enqPhone, setEnqPhone] = useState('');
  const [enqMessage, setEnqMessage] = useState('');
  const [enqSubmitting, setEnqSubmitting] = useState(false);

  // Site Visit form state
  const tomorrow = new Date(Date.now() + 86400000).toISOString().split('T')[0];
  const [visitDate, setVisitDate] = useState(tomorrow);
  const [timeSlot, setTimeSlot] = useState(TIME_SLOTS[1]);
  const [visitPhone, setVisitPhone] = useState('');
  const [visitNotes, setVisitNotes] = useState('');
  const [visitSubmitting, setVisitSubmitting] = useState(false);

  useEffect(() => {
    let active = true;
    setLoading(true);
    propertyApi
      .getById(id)
      .then((data) => {
        if (!active) return;
        setProperty(data);
        setActiveImage(0);
      })
      .catch(() => {
        if (active) setProperty(null);
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, [id]);

  useEffect(() => {
    if (user?.phone) {
      setEnqPhone(user.phone);
      setVisitPhone(user.phone);
    }
  }, [user]);

  const requireLogin = () => {
    if (!isAuthenticated) {
      showToast('Please sign in to submit an enquiry or schedule a site visit.', 'info');
      navigate('/login', { state: { from: `/properties/${id}` } });
      return false;
    }
    return true;
  };

  const handleEnquiry = async (e) => {
    e.preventDefault();
    if (!requireLogin()) return;
    if (enqMessage.trim().length < 5) {
      showToast('Please enter a message of at least 5 characters.', 'error');
      return;
    }
    setEnqSubmitting(true);
    try {
      await enquiryApi.create({
        propertyId: property.id,
        propertyTitle: property.title,
        propertyCity: property.city,
        agentId: property.agentId,
        agentName: property.agentName,
        customerPhone: enqPhone.trim(),
        message: enqMessage.trim(),
      });
      setEnqMessage('');
      showToast('Enquiry sent! The agent has been notified via Kafka.', 'success');
      refreshUnread();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to submit enquiry'), 'error');
    } finally {
      setEnqSubmitting(false);
    }
  };

  const handleScheduleVisit = async (e) => {
    e.preventDefault();
    if (!requireLogin()) return;
    if (!visitDate || !timeSlot) {
      showToast('Please choose a date and time slot.', 'error');
      return;
    }
    setVisitSubmitting(true);
    try {
      await visitApi.schedule({
        propertyId: property.id,
        propertyTitle: property.title,
        propertyLocality: property.locality,
        propertyCity: property.city,
        agentId: property.agentId,
        agentName: property.agentName,
        agentEmail: property.agentEmail,
        customerPhone: visitPhone.trim(),
        visitDate,
        timeSlot,
        notes: visitNotes.trim(),
      });
      setVisitNotes('');
      showToast(`Site visit requested for ${visitDate} (${timeSlot})!`, 'success');
      refreshUnread();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Could not schedule site visit'), 'error');
    } finally {
      setVisitSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="container section">
        <div className="empty-state">
          <div className="spinner" />
          <p>Loading property details...</p>
        </div>
      </div>
    );
  }

  if (!property) {
    return (
      <div className="container section">
        <div className="empty-state">
          <h3 className="mb-1">Property not found</h3>
          <p className="mb-2">This listing may have been removed or the backend is offline.</p>
          <Link to="/properties" className="btn btn-primary btn-sm">Back to Properties</Link>
        </div>
      </div>
    );
  }

  const gallery =
    property.images && property.images.length > 0
      ? property.images.map((i) => resolveImageUrl(i.imageUrl))
      : [resolveImageUrl(property.coverImageUrl)];

  const amenities = property.amenities
    ? property.amenities.split(',').map((a) => a.trim()).filter(Boolean)
    : [];

  const hasCoords = property.latitude != null && property.longitude != null;
  const mapUrl = hasCoords
    ? `https://www.openstreetmap.org/export/embed.html?bbox=${property.longitude - 0.015}%2C${property.latitude - 0.01}%2C${property.longitude + 0.015}%2C${property.latitude + 0.01}&layer=mapnik&marker=${property.latitude}%2C${property.longitude}`
    : null;

  return (
    <div className="container section">
      <div className="mb-2">
        <Link to="/properties" className="btn btn-ghost btn-sm">
          <ArrowLeft size={16} /> Back to Search Results
        </Link>
      </div>

      <div className="detail-layout">
        {/* Left: Photos, Specs, Amenities, Location */}
        <div className="stack" style={{ gap: '1.35rem' }}>
          <div>
            <div className="gallery-main">
              <img
                src={gallery[activeImage] || FALLBACK_IMAGE}
                alt={property.title}
                onError={(e) => { e.currentTarget.src = FALLBACK_IMAGE; }}
              />
            </div>
            {gallery.length > 1 && (
              <div className="gallery-thumbs">
                {gallery.map((url, idx) => (
                  <button
                    key={url + idx}
                    type="button"
                    className={`gallery-thumb ${idx === activeImage ? 'active' : ''}`}
                    style={{ padding: 0, background: 'none' }}
                    onClick={() => setActiveImage(idx)}
                  >
                    <img src={url} alt={`Photo ${idx + 1}`} onError={(e) => { e.currentTarget.src = FALLBACK_IMAGE; }} />
                  </button>
                ))}
              </div>
            )}
          </div>

          <div className="card card-pad stack">
            <div className="row-between">
              <div className="row">
                <span className={`badge ${property.listingType === 'RENT' ? 'badge-accent' : 'badge-primary'}`}>
                  For {property.listingType}
                </span>
                <StatusBadge status={property.status} />
                {property.verified && (
                  <span className="badge badge-green">
                    <BadgeCheck size={12} /> Admin Verified
                  </span>
                )}
              </div>
              <div className="property-price" style={{ fontSize: '1.55rem' }}>
                {formatINR(property.price, property.listingType)}
                {property.listingType === 'RENT' && <small>/ month</small>}
              </div>
            </div>

            <h1 style={{ fontSize: 'clamp(1.5rem, 2.6vw, 2.05rem)' }}>{property.title}</h1>
            <div className="property-location" style={{ fontSize: '0.95rem' }}>
              <MapPin size={16} color="var(--primary)" />
              <span>
                {property.address}, {property.locality}, {property.city}, {property.state}{' '}
                {property.pincode && `- ${property.pincode}`}
              </span>
            </div>

            <div className="kpi-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(125px, 1fr))', marginBottom: 0 }}>
              <div className="kpi-card" style={{ padding: '0.8rem' }}>
                <div>
                  <span className="kpi-label">Bedrooms</span>
                  <div className="row mt-1" style={{ gap: '0.35rem', fontWeight: 700 }}>
                    <BedDouble size={16} color="var(--primary)" /> {property.bedrooms || 0} BHK
                  </div>
                </div>
              </div>
              <div className="kpi-card" style={{ padding: '0.8rem' }}>
                <div>
                  <span className="kpi-label">Bathrooms</span>
                  <div className="row mt-1" style={{ gap: '0.35rem', fontWeight: 700 }}>
                    <Bath size={16} color="var(--primary)" /> {property.bathrooms || 0}
                  </div>
                </div>
              </div>
              <div className="kpi-card" style={{ padding: '0.8rem' }}>
                <div>
                  <span className="kpi-label">Built-up Area</span>
                  <div className="row mt-1" style={{ gap: '0.35rem', fontWeight: 700 }}>
                    <Maximize2 size={15} color="var(--primary)" /> {Number(property.areaSqFt || 0).toLocaleString('en-IN')} sq ft
                  </div>
                </div>
              </div>
              <div className="kpi-card" style={{ padding: '0.8rem' }}>
                <div>
                  <span className="kpi-label">Furnishing</span>
                  <div className="row mt-1" style={{ gap: '0.35rem', fontWeight: 700, fontSize: '0.88rem' }}>
                    <Sofa size={15} color="var(--primary)" /> {prettyLabel(property.furnishing || 'N/A')}
                  </div>
                </div>
              </div>
              <div className="kpi-card" style={{ padding: '0.8rem' }}>
                <div>
                  <span className="kpi-label">Floor</span>
                  <div className="row mt-1" style={{ gap: '0.35rem', fontWeight: 700 }}>
                    <Layers size={15} color="var(--primary)" /> {property.floorNumber ?? 0} / {property.totalFloors ?? '-'}
                  </div>
                </div>
              </div>
              <div className="kpi-card" style={{ padding: '0.8rem' }}>
                <div>
                  <span className="kpi-label">Facing / Park</span>
                  <div className="row mt-1" style={{ gap: '0.35rem', fontWeight: 700, fontSize: '0.88rem' }}>
                    <Compass size={15} color="var(--primary)" /> {property.facing || 'N/A'} · <Car size={14} /> {property.parkingSpaces ?? 0}
                  </div>
                </div>
              </div>
            </div>

            <div>
              <h3 style={{ fontSize: '1.15rem', marginBottom: '0.45rem' }}>Overview</h3>
              <p className="text-secondary">{property.description}</p>
            </div>

            {amenities.length > 0 && (
              <div>
                <h3 style={{ fontSize: '1.15rem', marginBottom: '0.6rem' }}>Amenities</h3>
                <div className="row" style={{ gap: '0.5rem' }}>
                  {amenities.map((a) => (
                    <span key={a} className="amenity-chip">{a}</span>
                  ))}
                </div>
              </div>
            )}
          </div>

          <div className="card card-pad stack">
            <h3 style={{ fontSize: '1.2rem' }}>Location & Nearby Landmarks</h3>
            <p className="text-sm text-secondary">
              <strong>Address:</strong> {property.address}, {property.locality}, {property.city}, {property.state}{' '}
              {property.pincode}
            </p>
            {property.landmarks && (
              <p className="text-sm text-secondary">
                <strong>Landmarks:</strong> {property.landmarks}
              </p>
            )}
            {mapUrl ? (
              <div className="map-frame">
                <iframe
                  title="Property Location Map"
                  src={mapUrl}
                  style={{ width: '100%', height: '100%', border: 0 }}
                  loading="lazy"
                />
              </div>
            ) : (
              <div className="empty-state" style={{ padding: '1.5rem' }}>
                Map coordinates not provided for this listing.
              </div>
            )}
          </div>
        </div>

        {/* Right: Agent Card + Schedule Site Visit / Enquiry */}
        <div className="stack" style={{ position: 'sticky', top: 88 }}>
          <div className="card card-pad stack">
            <div className="row-between">
              <div className="row">
                <div className="user-avatar" style={{ width: 44, height: 44, fontSize: '1rem' }}>
                  {property.agentName?.charAt(0) || 'A'}
                </div>
                <div>
                  <div style={{ fontWeight: 700 }}>{property.agentName}</div>
                  <div className="text-sm text-muted">Listing Agent</div>
                </div>
              </div>
              <span className="badge badge-green">
                <BadgeCheck size={12} /> Verified
              </span>
            </div>
            <div className="stack" style={{ gap: '0.35rem', fontSize: '0.88rem' }}>
              <span className="row text-secondary" style={{ gap: '0.4rem' }}>
                <Mail size={14} /> {property.agentEmail}
              </span>
              {property.agentPhone && (
                <span className="row text-secondary" style={{ gap: '0.4rem' }}>
                  <Phone size={14} /> {property.agentPhone}
                </span>
              )}
            </div>
          </div>

          <div className="card card-pad">
            <div className="tabs" style={{ marginBottom: '1rem' }}>
              <button
                type="button"
                className={`tab-btn ${activeAction === 'visit' ? 'active' : ''}`}
                onClick={() => setActiveAction('visit')}
              >
                <CalendarClock size={16} /> Schedule Visit
              </button>
              <button
                type="button"
                className={`tab-btn ${activeAction === 'enquiry' ? 'active' : ''}`}
                onClick={() => setActiveAction('enquiry')}
              >
                <MessageSquareMore size={16} /> Send Enquiry
              </button>
            </div>

            {activeAction === 'visit' ? (
              <form onSubmit={handleScheduleVisit} className="stack">
                <div className="form-group">
                  <label className="form-label">Preferred Date *</label>
                  <input
                    className="input"
                    type="date"
                    min={new Date().toISOString().split('T')[0]}
                    value={visitDate}
                    onChange={(e) => setVisitDate(e.target.value)}
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Time Slot *</label>
                  <div className="slot-grid">
                    {TIME_SLOTS.map((slot) => (
                      <button
                        key={slot}
                        type="button"
                        className={`slot-btn ${timeSlot === slot ? 'active' : ''}`}
                        onClick={() => setTimeSlot(slot)}
                      >
                        {slot}
                      </button>
                    ))}
                  </div>
                </div>
                <div className="form-group">
                  <label className="form-label">Your Phone</label>
                  <input
                    className="input"
                    placeholder="+91-9701122334"
                    value={visitPhone}
                    onChange={(e) => setVisitPhone(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Notes for Agent</label>
                  <textarea
                    className="textarea"
                    style={{ minHeight: 72 }}
                    placeholder="e.g., Would like to inspect parking and balcony view."
                    value={visitNotes}
                    onChange={(e) => setVisitNotes(e.target.value)}
                  />
                </div>
                <button type="submit" className="btn btn-primary btn-lg" disabled={visitSubmitting}>
                  {visitSubmitting ? 'Booking Slot...' : 'Book Site Visit'}
                </button>
                {!isAuthenticated && (
                  <p className="text-sm text-muted" style={{ textAlign: 'center' }}>
                    You’ll be asked to <Link to="/login" style={{ color: 'var(--primary)', fontWeight: 600 }}>sign in</Link> first.
                  </p>
                )}
              </form>
            ) : (
              <form onSubmit={handleEnquiry} className="stack">
                <div className="form-group">
                  <label className="form-label">Your Phone</label>
                  <input
                    className="input"
                    placeholder="+91-9701122334"
                    value={enqPhone}
                    onChange={(e) => setEnqPhone(e.target.value)}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Message *</label>
                  <textarea
                    className="textarea"
                    placeholder={`Hi ${property.agentName}, I'm interested in "${property.title}". Is the price negotiable and available for possession soon?`}
                    value={enqMessage}
                    onChange={(e) => setEnqMessage(e.target.value)}
                    required
                  />
                </div>
                <button type="submit" className="btn btn-accent btn-lg" disabled={enqSubmitting}>
                  {enqSubmitting ? 'Sending...' : 'Submit Property Enquiry'}
                </button>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
