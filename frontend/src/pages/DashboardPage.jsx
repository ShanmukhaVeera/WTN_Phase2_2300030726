import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Building2,
  CalendarClock,
  FileSignature,
  ImagePlus,
  MessageSquareMore,
  Pencil,
  Plus,
  Trash2,
  User,
} from 'lucide-react';
import { enquiryApi, propertyApi, transactionApi, userApi, visitApi } from '../api/services';
import ImageUploadModal from '../components/ImageUploadModal';
import Modal from '../components/Modal';
import PropertyFormModal from '../components/PropertyFormModal';
import StatusBadge from '../components/StatusBadge';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import {
  PROPERTY_STATUSES,
  TIME_SLOTS,
  extractErrorMessage,
  formatDate,
  formatINR,
  prettyLabel,
} from '../utils/format';

export default function DashboardPage() {
  const { user, isAgent, isAdmin, setUser, refreshUnread } = useAuth();
  const { showToast } = useToast();
  const canManageListings = isAgent || isAdmin;

  const [tab, setTab] = useState(canManageListings ? 'listings' : 'visits');
  const [loading, setLoading] = useState(true);
  const [properties, setProperties] = useState([]);
  const [enquiries, setEnquiries] = useState([]);
  const [visits, setVisits] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [profile, setProfile] = useState(null);

  // Modals
  const [showPropModal, setShowPropModal] = useState(false);
  const [editingProp, setEditingProp] = useState(null);
  const [photoProp, setPhotoProp] = useState(null);
  const [replyTarget, setReplyTarget] = useState(null);
  const [replyText, setReplyText] = useState('');
  const [rescheduleTarget, setRescheduleTarget] = useState(null);
  const [rescheduleDate, setRescheduleDate] = useState('');
  const [rescheduleSlot, setRescheduleSlot] = useState(TIME_SLOTS[0]);
  const [agentRemarks, setAgentRemarks] = useState('');
  const [showTxModal, setShowTxModal] = useState(false);
  const [txForm, setTxForm] = useState({
    propertyId: '',
    customerId: '4',
    customerName: 'Arjun Reddy',
    customerEmail: 'arjun.customer@estatehub.com',
    transactionType: 'SALE',
    agreedAmount: '',
    securityDeposit: '',
    startDate: new Date().toISOString().split('T')[0],
    endDate: '',
    notes: '',
  });

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [enqRes, visRes, txRes, profRes, propRes] = await Promise.allSettled([
        enquiryApi.mine(),
        visitApi.mine(),
        transactionApi.mine(),
        userApi.me(),
        canManageListings ? propertyApi.mine() : Promise.resolve([]),
      ]);
      if (enqRes.status === 'fulfilled') setEnquiries(enqRes.value);
      if (visRes.status === 'fulfilled') setVisits(visRes.value);
      if (txRes.status === 'fulfilled') setTransactions(txRes.value);
      if (profRes.status === 'fulfilled') setProfile(profRes.value);
      if (propRes.status === 'fulfilled') setProperties(propRes.value);
      refreshUnread();
    } finally {
      setLoading(false);
    }
  }, [canManageListings, refreshUnread]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handlePropertyStatus = async (id, status) => {
    try {
      await propertyApi.updateStatus(id, status);
      showToast(`Property marked ${prettyLabel(status)}`, 'success');
      loadData();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDeleteProperty = async (id) => {
    if (!window.confirm('Delete this property listing? This also removes it from SearchService via Kafka.')) return;
    try {
      await propertyApi.remove(id);
      showToast('Property deleted', 'info');
      loadData();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleReplySubmit = async (e) => {
    e.preventDefault();
    if (!replyTarget || replyText.trim().length < 2) return;
    try {
      await enquiryApi.respond(replyTarget.id, { agentResponse: replyText.trim(), status: 'RESPONDED' });
      showToast('Response sent! Customer notified via Kafka.', 'success');
      setReplyTarget(null);
      setReplyText('');
      loadData();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleCloseEnquiry = async (id) => {
    try {
      await enquiryApi.close(id);
      showToast('Enquiry closed', 'info');
      loadData();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleVisitAction = async (id, status, extra = {}) => {
    try {
      await visitApi.updateStatus(id, { status, ...extra });
      showToast(`Visit status updated to ${prettyLabel(status)}`, 'success');
      setRescheduleTarget(null);
      loadData();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleCreateTx = async (e) => {
    e.preventDefault();
    try {
      await transactionApi.create({
        propertyId: Number(txForm.propertyId),
        customerId: Number(txForm.customerId),
        customerName: txForm.customerName.trim(),
        customerEmail: txForm.customerEmail.trim(),
        transactionType: txForm.transactionType,
        agreedAmount: Number(txForm.agreedAmount),
        securityDeposit: txForm.securityDeposit ? Number(txForm.securityDeposit) : null,
        startDate: txForm.startDate || null,
        endDate: txForm.endDate || null,
        notes: txForm.notes.trim(),
      });
      showToast('Agreement created! Property moved to Under Offer.', 'success');
      setShowTxModal(false);
      loadData();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleTxStatus = async (id, status) => {
    try {
      await transactionApi.updateStatus(id, { status });
      showToast(`Transaction marked ${prettyLabel(status)}`, 'success');
      loadData();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    try {
      const updated = await userApi.updateMe({
        fullName: profile.fullName,
        phone: profile.phone || '',
        city: profile.city || '',
        address: profile.address || '',
        bio: profile.bio || '',
        agencyName: profile.agencyName || '',
        licenseNumber: profile.licenseNumber || '',
      });
      setProfile(updated);
      setUser({ ...user, fullName: updated.fullName, phone: updated.phone, city: updated.city, agencyName: updated.agencyName });
      showToast('Profile saved successfully!', 'success');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  return (
    <div className="container section">
      <div className="section-header">
        <div>
          <h2>Welcome, {user?.fullName}</h2>
          <p>
            <span className="badge badge-primary" style={{ marginRight: 8 }}>{user?.role}</span>
            Manage your listings, enquiries, site visits, agreements, and profile.
          </p>
        </div>
        {canManageListings && (
          <div className="row">
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => {
                setTxForm((p) => ({ ...p, propertyId: properties[0]?.id ? String(properties[0].id) : '' }));
                setShowTxModal(true);
              }}
            >
              <FileSignature size={16} /> New Agreement
            </button>
            <button
              type="button"
              className="btn btn-primary btn-sm"
              onClick={() => {
                setEditingProp(null);
                setShowPropModal(true);
              }}
            >
              <Plus size={16} /> Add Property
            </button>
          </div>
        )}
      </div>

      <div className="kpi-grid">
        {canManageListings && (
          <div className="kpi-card">
            <div>
              <div className="kpi-label">My Listings</div>
              <div className="kpi-value">{properties.length}</div>
            </div>
            <div className="kpi-icon" style={{ background: 'var(--primary-soft)', color: 'var(--primary)' }}>
              <Building2 size={20} />
            </div>
          </div>
        )}
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Enquiries</div>
            <div className="kpi-value">{enquiries.length}</div>
          </div>
          <div className="kpi-icon" style={{ background: 'var(--info-bg)', color: 'var(--info)' }}>
            <MessageSquareMore size={20} />
          </div>
        </div>
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Site Visits</div>
            <div className="kpi-value">{visits.length}</div>
          </div>
          <div className="kpi-icon" style={{ background: 'var(--accent-soft)', color: 'var(--accent)' }}>
            <CalendarClock size={20} />
          </div>
        </div>
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Rental & Sale Deals</div>
            <div className="kpi-value">{transactions.length}</div>
          </div>
          <div className="kpi-icon" style={{ background: 'var(--success-bg)', color: 'var(--success)' }}>
            <FileSignature size={20} />
          </div>
        </div>
      </div>

      <div className="tabs">
        {canManageListings && (
          <button type="button" className={`tab-btn ${tab === 'listings' ? 'active' : ''}`} onClick={() => setTab('listings')}>
            <Building2 size={16} /> My Listings ({properties.length})
          </button>
        )}
        <button type="button" className={`tab-btn ${tab === 'visits' ? 'active' : ''}`} onClick={() => setTab('visits')}>
          <CalendarClock size={16} /> Site Visits ({visits.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'enquiries' ? 'active' : ''}`} onClick={() => setTab('enquiries')}>
          <MessageSquareMore size={16} /> Enquiries ({enquiries.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'transactions' ? 'active' : ''}`} onClick={() => setTab('transactions')}>
          <FileSignature size={16} /> Rentals & Sales ({transactions.length})
        </button>
        <button type="button" className={`tab-btn ${tab === 'profile' ? 'active' : ''}`} onClick={() => setTab('profile')}>
          <User size={16} /> Profile
        </button>
      </div>

      {loading ? (
        <div className="empty-state">
          <div className="spinner" />
          <p>Loading your dashboard data...</p>
        </div>
      ) : (
        <>
          {/* LISTINGS */}
          {tab === 'listings' && canManageListings && (
            properties.length === 0 ? (
              <div className="empty-state">
                <p className="mb-2">You haven’t published any properties yet.</p>
                <button type="button" className="btn btn-primary btn-sm" onClick={() => { setEditingProp(null); setShowPropModal(true); }}>
                  <Plus size={15} /> Create Your First Listing
                </button>
              </div>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Property</th>
                      <th>Type</th>
                      <th>Price</th>
                      <th>Status</th>
                      <th>Verified</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {properties.map((p) => (
                      <tr key={p.id}>
                        <td>
                          <Link to={`/properties/${p.id}`} style={{ fontWeight: 700, color: 'var(--primary)' }}>
                            {p.title}
                          </Link>
                          <div className="text-sm text-muted">{p.locality}, {p.city} · {p.bedrooms} BHK</div>
                        </td>
                        <td>
                          <span className={`badge ${p.listingType === 'RENT' ? 'badge-accent' : 'badge-primary'}`}>
                            {p.listingType}
                          </span>
                        </td>
                        <td style={{ fontWeight: 700 }}>{formatINR(p.price, p.listingType)}</td>
                        <td>
                          <select
                            className="select"
                            style={{ width: 'auto', padding: '0.3rem 0.55rem', fontSize: '0.82rem' }}
                            value={p.status}
                            onChange={(e) => handlePropertyStatus(p.id, e.target.value)}
                          >
                            {PROPERTY_STATUSES.map((s) => (
                              <option key={s} value={s}>{prettyLabel(s)}</option>
                            ))}
                          </select>
                        </td>
                        <td>{p.verified ? <StatusBadge status="CONFIRMED" /> : <StatusBadge status="PENDING" />}</td>
                        <td>
                          <div className="row" style={{ gap: '0.35rem', flexWrap: 'nowrap' }}>
                            <button type="button" className="btn btn-outline btn-sm" title="Manage Photos" onClick={() => setPhotoProp(p)}>
                              <ImagePlus size={14} />
                            </button>
                            <button type="button" className="btn btn-outline btn-sm" title="Edit Listing" onClick={() => { setEditingProp(p); setShowPropModal(true); }}>
                              <Pencil size={14} />
                            </button>
                            <button type="button" className="btn btn-danger btn-sm" title="Delete Listing" onClick={() => handleDeleteProperty(p.id)}>
                              <Trash2 size={14} />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
          )}

          {/* SITE VISITS */}
          {tab === 'visits' && (
            visits.length === 0 ? (
              <div className="empty-state">
                <p className="mb-2">No site visits scheduled yet.</p>
                <Link to="/properties" className="btn btn-primary btn-sm">Explore Properties</Link>
              </div>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Property</th>
                      <th>{canManageListings ? 'Customer' : 'Agent'}</th>
                      <th>Date & Slot</th>
                      <th>Status</th>
                      <th>Notes / Remarks</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {visits.map((v) => (
                      <tr key={v.id}>
                        <td>
                          <Link to={`/properties/${v.propertyId}`} style={{ fontWeight: 700, color: 'var(--primary)' }}>
                            {v.propertyTitle}
                          </Link>
                          <div className="text-sm text-muted">{v.propertyLocality}, {v.propertyCity}</div>
                        </td>
                        <td>
                          <div style={{ fontWeight: 600 }}>{canManageListings ? v.customerName : v.agentName}</div>
                          <div className="text-sm text-muted">{canManageListings ? v.customerEmail : v.agentEmail}</div>
                        </td>
                        <td>
                          <div style={{ fontWeight: 600 }}>{formatDate(v.visitDate)}</div>
                          <div className="text-sm text-muted">{v.timeSlot}</div>
                        </td>
                        <td><StatusBadge status={v.status} /></td>
                        <td className="text-sm text-secondary" style={{ maxWidth: 220 }}>
                          {v.notes && <div><strong>Note:</strong> {v.notes}</div>}
                          {v.agentRemarks && <div><strong>Agent:</strong> {v.agentRemarks}</div>}
                        </td>
                        <td>
                          <div className="row" style={{ gap: '0.35rem' }}>
                            {canManageListings && v.status === 'PENDING' && (
                              <button type="button" className="btn btn-primary btn-sm" onClick={() => handleVisitAction(v.id, 'CONFIRMED')}>
                                Confirm
                              </button>
                            )}
                            {canManageListings && ['PENDING', 'CONFIRMED', 'RESCHEDULED'].includes(v.status) && (
                              <>
                                <button
                                  type="button"
                                  className="btn btn-outline btn-sm"
                                  onClick={() => {
                                    setRescheduleTarget(v);
                                    setRescheduleDate(v.visitDate);
                                    setRescheduleSlot(v.timeSlot);
                                    setAgentRemarks(v.agentRemarks || '');
                                  }}
                                >
                                  Reschedule
                                </button>
                                <button type="button" className="btn btn-outline btn-sm" onClick={() => handleVisitAction(v.id, 'COMPLETED')}>
                                  Complete
                                </button>
                              </>
                            )}
                            {['PENDING', 'CONFIRMED', 'RESCHEDULED'].includes(v.status) && (
                              <button type="button" className="btn btn-danger btn-sm" onClick={() => handleVisitAction(v.id, 'CANCELLED')}>
                                Cancel
                              </button>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
          )}

          {/* ENQUIRIES */}
          {tab === 'enquiries' && (
            enquiries.length === 0 ? (
              <div className="empty-state">No enquiries found yet.</div>
            ) : (
              <div className="stack">
                {enquiries.map((e) => (
                  <div key={e.id} className="card card-pad stack" style={{ gap: '0.6rem' }}>
                    <div className="row-between">
                      <div>
                        <Link to={`/properties/${e.propertyId}`} style={{ fontWeight: 700, fontSize: '1.02rem', color: 'var(--primary)' }}>
                          {e.propertyTitle}
                        </Link>
                        <div className="text-sm text-muted">
                          {e.propertyCity} · Customer: <strong>{e.customerName}</strong> ({e.customerEmail}) · Agent: <strong>{e.agentName}</strong>
                        </div>
                      </div>
                      <StatusBadge status={e.status} />
                    </div>
                    <p className="text-secondary" style={{ background: 'var(--surface-alt)', padding: '0.7rem 0.9rem', borderRadius: 8 }}>
                      {e.message}
                    </p>
                    {e.agentResponse && (
                      <p className="text-sm" style={{ background: 'var(--primary-soft)', padding: '0.7rem 0.9rem', borderRadius: 8, color: 'var(--primary)' }}>
                        <strong>Agent Response:</strong> {e.agentResponse}
                      </p>
                    )}
                    <div className="row" style={{ justifyContent: 'flex-end' }}>
                      {canManageListings && e.status !== 'CLOSED' && (
                        <button
                          type="button"
                          className="btn btn-primary btn-sm"
                          onClick={() => {
                            setReplyTarget(e);
                            setReplyText(e.agentResponse || '');
                          }}
                        >
                          {e.agentResponse ? 'Update Reply' : 'Respond'}
                        </button>
                      )}
                      {e.status !== 'CLOSED' && (
                        <button type="button" className="btn btn-outline btn-sm" onClick={() => handleCloseEnquiry(e.id)}>
                          Close Enquiry
                        </button>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            )
          )}

          {/* TRANSACTIONS */}
          {tab === 'transactions' && (
            transactions.length === 0 ? (
              <div className="empty-state">No rental or sale agreements recorded yet.</div>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Reference</th>
                      <th>Property</th>
                      <th>Customer / Agent</th>
                      <th>Type & Amount</th>
                      <th>Period</th>
                      <th>Status</th>
                      {canManageListings && <th>Actions</th>}
                    </tr>
                  </thead>
                  <tbody>
                    {transactions.map((t) => (
                      <tr key={t.id}>
                        <td style={{ fontFamily: 'monospace', fontWeight: 700 }}>{t.referenceNumber}</td>
                        <td>{t.propertyTitle}</td>
                        <td>
                          <div><strong>{t.customerName}</strong> ({t.customerEmail})</div>
                          <div className="text-sm text-muted">Agent: {t.agentName}</div>
                        </td>
                        <td>
                          <span className={`badge ${t.transactionType === 'RENT' ? 'badge-accent' : 'badge-primary'}`}>
                            {t.transactionType}
                          </span>{' '}
                          <strong>{formatINR(t.agreedAmount, t.transactionType)}</strong>
                          {t.securityDeposit && <div className="text-sm text-muted">Deposit: {formatINR(t.securityDeposit)}</div>}
                        </td>
                        <td className="text-sm">{formatDate(t.startDate)} {t.endDate ? `→ ${formatDate(t.endDate)}` : ''}</td>
                        <td><StatusBadge status={t.status} /></td>
                        {canManageListings && (
                          <td>
                            <div className="row" style={{ gap: '0.3rem' }}>
                              {t.status === 'PENDING' && (
                                <button type="button" className="btn btn-primary btn-sm" onClick={() => handleTxStatus(t.id, t.transactionType === 'RENT' ? 'ACTIVE' : 'COMPLETED')}>
                                  Mark {t.transactionType === 'RENT' ? 'Rented' : 'Sold'}
                                </button>
                              )}
                              {['PENDING', 'ACTIVE'].includes(t.status) && (
                                <button type="button" className="btn btn-danger btn-sm" onClick={() => handleTxStatus(t.id, 'CANCELLED')}>
                                  Cancel
                                </button>
                              )}
                            </div>
                          </td>
                        )}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
          )}

          {/* PROFILE */}
          {tab === 'profile' && profile && (
            <div className="card card-pad" style={{ maxWidth: 680 }}>
              <h3 className="mb-2" style={{ fontSize: '1.25rem' }}>My Profile ({profile.role})</h3>
              <form onSubmit={handleSaveProfile} className="stack">
                <div className="form-grid">
                  <div className="form-group">
                    <label className="form-label">Full Name *</label>
                    <input className="input" value={profile.fullName || ''} onChange={(e) => setProfile({ ...profile, fullName: e.target.value })} required />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Email (read-only)</label>
                    <input className="input" value={profile.email || ''} disabled />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Phone</label>
                    <input className="input" value={profile.phone || ''} onChange={(e) => setProfile({ ...profile, phone: e.target.value })} />
                  </div>
                  <div className="form-group">
                    <label className="form-label">City</label>
                    <input className="input" value={profile.city || ''} onChange={(e) => setProfile({ ...profile, city: e.target.value })} />
                  </div>
                  <div className="form-group full">
                    <label className="form-label">Address</label>
                    <input className="input" value={profile.address || ''} onChange={(e) => setProfile({ ...profile, address: e.target.value })} />
                  </div>
                  {canManageListings && (
                    <>
                      <div className="form-group">
                        <label className="form-label">Agency Name</label>
                        <input className="input" value={profile.agencyName || ''} onChange={(e) => setProfile({ ...profile, agencyName: e.target.value })} />
                      </div>
                      <div className="form-group">
                        <label className="form-label">RERA License Number</label>
                        <input className="input" value={profile.licenseNumber || ''} onChange={(e) => setProfile({ ...profile, licenseNumber: e.target.value })} />
                      </div>
                    </>
                  )}
                  <div className="form-group full">
                    <label className="form-label">Bio</label>
                    <textarea className="textarea" value={profile.bio || ''} onChange={(e) => setProfile({ ...profile, bio: e.target.value })} />
                  </div>
                </div>
                <div className="row" style={{ justifyContent: 'flex-end' }}>
                  <button type="submit" className="btn btn-primary">Save Changes</button>
                </div>
              </form>
            </div>
          )}
        </>
      )}

      {showPropModal && (
        <PropertyFormModal
          initialProperty={editingProp}
          onClose={() => setShowPropModal(false)}
          onSaved={() => {
            setShowPropModal(false);
            loadData();
          }}
        />
      )}

      {photoProp && (
        <ImageUploadModal
          property={photoProp}
          onClose={() => setPhotoProp(null)}
          onUpdated={loadData}
        />
      )}

      {replyTarget && (
        <Modal title="Respond to Enquiry" onClose={() => setReplyTarget(null)} maxWidth={520}>
          <form onSubmit={handleReplySubmit} className="stack">
            <p className="text-sm text-secondary">
              <strong>{replyTarget.customerName}:</strong> {replyTarget.message}
            </p>
            <textarea
              className="textarea"
              placeholder="Write your reply to the customer..."
              value={replyText}
              onChange={(e) => setReplyText(e.target.value)}
              required
            />
            <div className="row" style={{ justifyContent: 'flex-end' }}>
              <button type="button" className="btn btn-outline" onClick={() => setReplyTarget(null)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Send Reply</button>
            </div>
          </form>
        </Modal>
      )}

      {rescheduleTarget && (
        <Modal title="Reschedule Site Visit" onClose={() => setRescheduleTarget(null)} maxWidth={500}>
          <div className="stack">
            <div className="form-group">
              <label className="form-label">New Date</label>
              <input className="input" type="date" value={rescheduleDate} onChange={(e) => setRescheduleDate(e.target.value)} />
            </div>
            <div className="form-group">
              <label className="form-label">New Time Slot</label>
              <select className="select" value={rescheduleSlot} onChange={(e) => setRescheduleSlot(e.target.value)}>
                {TIME_SLOTS.map((s) => <option key={s} value={s}>{s}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Remarks</label>
              <input className="input" value={agentRemarks} onChange={(e) => setAgentRemarks(e.target.value)} placeholder="Reason or meeting instructions" />
            </div>
            <div className="row" style={{ justifyContent: 'flex-end' }}>
              <button type="button" className="btn btn-outline" onClick={() => setRescheduleTarget(null)}>Cancel</button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={() => handleVisitAction(rescheduleTarget.id, 'RESCHEDULED', {
                  rescheduledDate: rescheduleDate,
                  rescheduledSlot: rescheduleSlot,
                  agentRemarks,
                })}
              >
                Save Schedule
              </button>
            </div>
          </div>
        </Modal>
      )}

      {showTxModal && (
        <Modal title="Create Rental / Sale Agreement" onClose={() => setShowTxModal(false)} maxWidth={600}>
          <form onSubmit={handleCreateTx} className="stack">
            <div className="form-grid">
              <div className="form-group full">
                <label className="form-label">Property *</label>
                <select className="select" value={txForm.propertyId} onChange={(e) => setTxForm({ ...txForm, propertyId: e.target.value })} required>
                  <option value="">Select property...</option>
                  {properties.map((p) => (
                    <option key={p.id} value={p.id}>{p.title} ({p.city})</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Transaction Type</label>
                <select className="select" value={txForm.transactionType} onChange={(e) => setTxForm({ ...txForm, transactionType: e.target.value })}>
                  <option value="SALE">Sale</option>
                  <option value="RENT">Rental Lease</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Agreed Amount (INR) *</label>
                <input className="input" type="number" min="1000" value={txForm.agreedAmount} onChange={(e) => setTxForm({ ...txForm, agreedAmount: e.target.value })} required />
              </div>
              <div className="form-group">
                <label className="form-label">Customer Auth ID *</label>
                <input className="input" type="number" value={txForm.customerId} onChange={(e) => setTxForm({ ...txForm, customerId: e.target.value })} required />
              </div>
              <div className="form-group">
                <label className="form-label">Customer Name *</label>
                <input className="input" value={txForm.customerName} onChange={(e) => setTxForm({ ...txForm, customerName: e.target.value })} required />
              </div>
              <div className="form-group full">
                <label className="form-label">Customer Email *</label>
                <input className="input" type="email" value={txForm.customerEmail} onChange={(e) => setTxForm({ ...txForm, customerEmail: e.target.value })} required />
              </div>
              <div className="form-group">
                <label className="form-label">Start Date</label>
                <input className="input" type="date" value={txForm.startDate} onChange={(e) => setTxForm({ ...txForm, startDate: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">End Date (if Rent)</label>
                <input className="input" type="date" value={txForm.endDate} onChange={(e) => setTxForm({ ...txForm, endDate: e.target.value })} />
              </div>
              <div className="form-group full">
                <label className="form-label">Notes</label>
                <input className="input" value={txForm.notes} onChange={(e) => setTxForm({ ...txForm, notes: e.target.value })} placeholder="Agreement terms or booking notes" />
              </div>
            </div>
            <div className="row" style={{ justifyContent: 'flex-end' }}>
              <button type="button" className="btn btn-outline" onClick={() => setShowTxModal(false)}>Cancel</button>
              <button type="submit" className="btn btn-primary">Record Agreement</button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
}
