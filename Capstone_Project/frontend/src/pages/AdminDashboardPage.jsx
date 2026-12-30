import { useCallback, useEffect, useState } from 'react';
import {
  Activity,
  BadgeCheck,
  Building2,
  CalendarClock,
  RefreshCw,
  ShieldCheck,
  Star,
  Trash2,
  Users,
} from 'lucide-react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import {
  authApi,
  enquiryApi,
  notificationApi,
  propertyApi,
  searchApi,
  transactionApi,
  userApi,
  visitApi,
} from '../api/services';
import StatusBadge from '../components/StatusBadge';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage, formatDate, formatDateTime, formatINR } from '../utils/format';

const CHART_COLORS = ['#1b4332', '#c86d3b', '#2d6a4f', '#d97706', '#3b82f6'];

export default function AdminDashboardPage() {
  const { showToast } = useToast();
  const [tab, setTab] = useState('overview');
  const [loading, setLoading] = useState(true);

  const [propStats, setPropStats] = useState(null);
  const [userStats, setUserStats] = useState(null);
  const [enqStats, setEnqStats] = useState(null);
  const [visitStats, setVisitStats] = useState(null);
  const [cities, setCities] = useState([]);
  const [properties, setProperties] = useState([]);
  const [users, setUsers] = useState([]);
  const [enquiries, setEnquiries] = useState([]);
  const [visits, setVisits] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [events, setEvents] = useState([]);

  const loadAll = useCallback(async () => {
    setLoading(true);
    try {
      const results = await Promise.allSettled([
        propertyApi.adminStats(),
        userApi.stats(),
        enquiryApi.stats(),
        visitApi.stats(),
        searchApi.cities(),
        propertyApi.listAll(),
        userApi.listAll(),
        enquiryApi.listAll(),
        visitApi.listAll(),
        transactionApi.listAll(),
        notificationApi.adminAll(),
      ]);
      const get = (i, fallback) => (results[i].status === 'fulfilled' ? results[i].value : fallback);
      setPropStats(get(0, null));
      setUserStats(get(1, null));
      setEnqStats(get(2, null));
      setVisitStats(get(3, null));
      setCities(get(4, []));
      setProperties(get(5, []));
      setUsers(get(6, []));
      setEnquiries(get(7, []));
      setVisits(get(8, []));
      setTransactions(get(9, []));
      setEvents(get(10, []));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const handleVerifyProp = async (p) => {
    try {
      await propertyApi.adminVerify(p.id, !p.verified);
      showToast(`Property ${!p.verified ? 'verified' : 'unverified'}`, 'success');
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleFeatureProp = async (p) => {
    try {
      await propertyApi.adminFeatured(p.id, !p.featured);
      showToast(`Property ${!p.featured ? 'marked featured' : 'removed from featured'}`, 'success');
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDeleteProp = async (id) => {
    if (!window.confirm('Delete this property listing permanently?')) return;
    try {
      await propertyApi.remove(id);
      showToast('Property deleted', 'info');
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleVerifyAgent = async (u) => {
    try {
      await userApi.verify(u.authUserId, !u.verified);
      showToast(`${u.fullName} ${!u.verified ? 'verified' : 'unverified'}`, 'success');
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleToggleUserActive = async (u) => {
    try {
      const next = !u.active;
      await Promise.allSettled([
        authApi.adminUpdateStatus(u.authUserId, next),
        userApi.setStatus(u.authUserId, next),
      ]);
      showToast(`${u.fullName} ${next ? 'activated' : 'deactivated'}`, 'success');
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleReindex = async () => {
    try {
      const res = await propertyApi.adminReindex();
      showToast(`Kafka reindex published ${res.published} property events!`, 'success');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleSyncSearch = async () => {
    try {
      const res = await searchApi.sync();
      showToast(`SearchService synced ${res.synced} listings from PropertyService!`, 'success');
      loadAll();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const statusChartData = propStats
    ? [
        { name: 'Available', value: propStats.availableProperties },
        { name: 'Rented', value: propStats.rentedProperties },
        { name: 'Sold', value: propStats.soldProperties },
      ].filter((d) => d.value > 0)
    : [];

  return (
    <div className="container section">
      <div className="section-header">
        <div>
          <h2 className="row" style={{ gap: '0.5rem' }}>
            <ShieldCheck size={26} color="var(--primary)" /> Admin Dashboard
          </h2>
          <p>Cross-microservice analytics, moderation, user controls, and Kafka event log.</p>
        </div>
        <div className="row">
          <button type="button" className="btn btn-outline btn-sm" onClick={handleReindex}>
            <RefreshCw size={14} /> Kafka Reindex
          </button>
          <button type="button" className="btn btn-outline btn-sm" onClick={handleSyncSearch}>
            <RefreshCw size={14} /> Sync Search Index
          </button>
          <button type="button" className="btn btn-primary btn-sm" onClick={loadAll}>
            Refresh All
          </button>
        </div>
      </div>

      <div className="kpi-grid">
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Total Properties</div>
            <div className="kpi-value">{propStats?.totalProperties ?? properties.length}</div>
            <div className="text-sm text-muted">{propStats?.verifiedProperties ?? 0} verified</div>
          </div>
          <div className="kpi-icon" style={{ background: 'var(--primary-soft)', color: 'var(--primary)' }}>
            <Building2 size={20} />
          </div>
        </div>
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Registered Users</div>
            <div className="kpi-value">{userStats?.totalUsers ?? users.length}</div>
            <div className="text-sm text-muted">{userStats?.totalAgents ?? 0} agents · {userStats?.totalCustomers ?? 0} customers</div>
          </div>
          <div className="kpi-icon" style={{ background: 'var(--info-bg)', color: 'var(--info)' }}>
            <Users size={20} />
          </div>
        </div>
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Enquiries & Visits</div>
            <div className="kpi-value">{(enqStats?.totalEnquiries ?? 0) + (visitStats?.totalVisits ?? 0)}</div>
            <div className="text-sm text-muted">{enqStats?.openEnquiries ?? 0} open · {visitStats?.pendingVisits ?? 0} pending visits</div>
          </div>
          <div className="kpi-icon" style={{ background: 'var(--accent-soft)', color: 'var(--accent)' }}>
            <CalendarClock size={20} />
          </div>
        </div>
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Kafka Audit Events</div>
            <div className="kpi-value">{events.length}</div>
            <div className="text-sm text-muted">{transactions.length} sale/rent deals</div>
          </div>
          <div className="kpi-icon" style={{ background: 'var(--success-bg)', color: 'var(--success)' }}>
            <Activity size={20} />
          </div>
        </div>
      </div>

      <div className="tabs">
        {['overview', 'properties', 'users', 'enquiries', 'visits', 'transactions', 'kafka'].map((t) => (
          <button key={t} type="button" className={`tab-btn ${tab === t ? 'active' : ''}`} onClick={() => setTab(t)}>
            {t === 'kafka' ? 'Kafka Events' : t.charAt(0).toUpperCase() + t.slice(1)}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="empty-state">
          <div className="spinner" />
          <p>Aggregating platform metrics from 7 microservices...</p>
        </div>
      ) : (
        <>
          {tab === 'overview' && (
            <div className="charts-grid">
              <div className="card card-pad">
                <h3 className="mb-2" style={{ fontSize: '1.15rem' }}>Available Listings by City</h3>
                {cities.length === 0 ? (
                  <p className="text-muted text-sm">No city metrics available yet.</p>
                ) : (
                  <div style={{ width: '100%', height: 280 }}>
                    <ResponsiveContainer>
                      <BarChart data={cities}>
                        <CartesianGrid strokeDasharray="3 3" stroke="#e5e1d8" />
                        <XAxis dataKey="city" />
                        <YAxis allowDecimals={false} />
                        <Tooltip />
                        <Bar dataKey="count" name="Listings" fill="#1b4332" radius={[6, 6, 0, 0]} />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                )}
              </div>

              <div className="card card-pad">
                <h3 className="mb-2" style={{ fontSize: '1.15rem' }}>Property Status Breakdown</h3>
                {statusChartData.length === 0 ? (
                  <p className="text-muted text-sm">No property status data yet.</p>
                ) : (
                  <div style={{ width: '100%', height: 280 }}>
                    <ResponsiveContainer>
                      <PieChart>
                        <Pie data={statusChartData} dataKey="value" nameKey="name" innerRadius={55} outerRadius={90} paddingAngle={4}>
                          {statusChartData.map((_, idx) => (
                            <Cell key={idx} fill={CHART_COLORS[idx % CHART_COLORS.length]} />
                          ))}
                        </Pie>
                        <Tooltip />
                        <Legend />
                      </PieChart>
                    </ResponsiveContainer>
                  </div>
                )}
              </div>
            </div>
          )}

          {tab === 'properties' && (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Title & Location</th>
                    <th>Agent</th>
                    <th>Price</th>
                    <th>Status</th>
                    <th>Flags</th>
                    <th>Moderation</th>
                  </tr>
                </thead>
                <tbody>
                  {properties.map((p) => (
                    <tr key={p.id}>
                      <td>
                        <strong>{p.title}</strong>
                        <div className="text-sm text-muted">{p.locality}, {p.city}</div>
                      </td>
                      <td className="text-sm">{p.agentName}</td>
                      <td>{formatINR(p.price, p.listingType)}</td>
                      <td><StatusBadge status={p.status} /></td>
                      <td>
                        <div className="row" style={{ gap: '0.3rem' }}>
                          {p.verified && <span className="badge badge-green">Verified</span>}
                          {p.featured && <span className="badge badge-amber">Featured</span>}
                        </div>
                      </td>
                      <td>
                        <div className="row" style={{ gap: '0.35rem' }}>
                          <button type="button" className="btn btn-outline btn-sm" onClick={() => handleVerifyProp(p)}>
                            <BadgeCheck size={14} /> {p.verified ? 'Unverify' : 'Verify'}
                          </button>
                          <button type="button" className="btn btn-outline btn-sm" onClick={() => handleFeatureProp(p)}>
                            <Star size={14} /> {p.featured ? 'Unfeature' : 'Feature'}
                          </button>
                          <button type="button" className="btn btn-danger btn-sm" onClick={() => handleDeleteProp(p.id)}>
                            <Trash2 size={14} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'users' && (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>User</th>
                    <th>Role</th>
                    <th>City / Agency</th>
                    <th>Verified</th>
                    <th>Account</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map((u) => (
                    <tr key={u.id}>
                      <td>
                        <strong>{u.fullName}</strong>
                        <div className="text-sm text-muted">{u.email}</div>
                      </td>
                      <td><span className="badge badge-primary">{u.role}</span></td>
                      <td className="text-sm">{u.city || '—'} {u.agencyName ? `· ${u.agencyName}` : ''}</td>
                      <td>{u.verified ? <span className="badge badge-green">Yes</span> : <span className="badge badge-neutral">No</span>}</td>
                      <td>{u.active ? <span className="badge badge-green">Active</span> : <span className="badge badge-red">Disabled</span>}</td>
                      <td>
                        <div className="row" style={{ gap: '0.35rem' }}>
                          {u.role === 'AGENT' && (
                            <button type="button" className="btn btn-outline btn-sm" onClick={() => handleVerifyAgent(u)}>
                              {u.verified ? 'Unverify' : 'Verify Agent'}
                            </button>
                          )}
                          {u.role !== 'ADMIN' && (
                            <button type="button" className={`btn btn-sm ${u.active ? 'btn-danger' : 'btn-primary'}`} onClick={() => handleToggleUserActive(u)}>
                              {u.active ? 'Disable' : 'Activate'}
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'enquiries' && (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Property</th><th>Customer</th><th>Agent</th><th>Message</th><th>Status</th></tr>
                </thead>
                <tbody>
                  {enquiries.map((e) => (
                    <tr key={e.id}>
                      <td><strong>{e.propertyTitle}</strong><div className="text-sm text-muted">{e.propertyCity}</div></td>
                      <td className="text-sm">{e.customerName}</td>
                      <td className="text-sm">{e.agentName}</td>
                      <td className="text-sm" style={{ maxWidth: 280 }}>{e.message}</td>
                      <td><StatusBadge status={e.status} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'visits' && (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Property</th><th>Customer</th><th>Agent</th><th>Date & Slot</th><th>Status</th></tr>
                </thead>
                <tbody>
                  {visits.map((v) => (
                    <tr key={v.id}>
                      <td><strong>{v.propertyTitle}</strong><div className="text-sm text-muted">{v.propertyCity}</div></td>
                      <td className="text-sm">{v.customerName}</td>
                      <td className="text-sm">{v.agentName}</td>
                      <td className="text-sm">{formatDate(v.visitDate)} · {v.timeSlot}</td>
                      <td><StatusBadge status={v.status} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'transactions' && (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Ref</th><th>Property</th><th>Type</th><th>Amount</th><th>Customer</th><th>Status</th></tr>
                </thead>
                <tbody>
                  {transactions.map((t) => (
                    <tr key={t.id}>
                      <td style={{ fontFamily: 'monospace', fontWeight: 700 }}>{t.referenceNumber}</td>
                      <td>{t.propertyTitle}</td>
                      <td><span className="badge badge-primary">{t.transactionType}</span></td>
                      <td><strong>{formatINR(t.agreedAmount, t.transactionType)}</strong></td>
                      <td className="text-sm">{t.customerName}</td>
                      <td><StatusBadge status={t.status} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {tab === 'kafka' && (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Topic</th><th>Event Type</th><th>Recipient ID</th><th>Message</th><th>Timestamp</th></tr>
                </thead>
                <tbody>
                  {events.length === 0 ? (
                    <tr><td colSpan={5} style={{ textAlign: 'center', padding: '2rem' }}>No Kafka events logged yet.</td></tr>
                  ) : (
                    events.map((ev) => (
                      <tr key={ev.id}>
                        <td><span className="badge badge-blue">{ev.sourceTopic}</span></td>
                        <td><span className="badge badge-neutral">{ev.eventType}</span></td>
                        <td>#{ev.recipientUserId}</td>
                        <td className="text-sm"><strong>{ev.title}:</strong> {ev.message}</td>
                        <td className="text-sm text-muted">{formatDateTime(ev.createdAt)}</td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </div>
  );
}
