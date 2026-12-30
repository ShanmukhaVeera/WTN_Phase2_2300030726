import { useCallback, useEffect, useState } from 'react';
import { Bell, CheckCheck } from 'lucide-react';
import { notificationApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage, formatDateTime } from '../utils/format';

export default function NotificationsPage() {
  const { refreshUnread } = useAuth();
  const { showToast } = useToast();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [onlyUnread, setOnlyUnread] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const data = await notificationApi.mine();
      setItems(data);
      refreshUnread();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Could not load notifications'), 'error');
    } finally {
      setLoading(false);
    }
  }, [refreshUnread, showToast]);

  useEffect(() => {
    load();
  }, [load]);

  const markRead = async (id) => {
    try {
      await notificationApi.markRead(id);
      setItems((prev) => prev.map((n) => (n.id === id ? { ...n, readFlag: true } : n)));
      refreshUnread();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const markAllRead = async () => {
    try {
      await notificationApi.markAllRead();
      setItems((prev) => prev.map((n) => ({ ...n, readFlag: true })));
      refreshUnread();
      showToast('All notifications marked as read', 'success');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const visible = onlyUnread ? items.filter((n) => !n.readFlag) : items;

  return (
    <div className="container section" style={{ maxWidth: 860 }}>
      <div className="section-header">
        <div>
          <h2 className="row" style={{ gap: '0.5rem' }}>
            <Bell size={24} color="var(--primary)" /> Notifications
          </h2>
          <p>Asynchronous updates consumed from Apache Kafka topics in real time.</p>
        </div>
        <div className="row">
          <button
            type="button"
            className={`btn btn-sm ${onlyUnread ? 'btn-primary' : 'btn-outline'}`}
            onClick={() => setOnlyUnread((v) => !v)}
          >
            {onlyUnread ? 'Showing Unread' : 'Filter Unread'}
          </button>
          <button type="button" className="btn btn-outline btn-sm" onClick={markAllRead}>
            <CheckCheck size={15} /> Mark All Read
          </button>
        </div>
      </div>

      {loading ? (
        <div className="empty-state">
          <div className="spinner" />
          <p>Loading notifications...</p>
        </div>
      ) : visible.length === 0 ? (
        <div className="empty-state">
          <Bell size={30} style={{ margin: '0 auto 0.6rem', opacity: 0.45 }} />
          <p>{onlyUnread ? 'No unread notifications!' : 'No notifications yet. Events appear here as enquiries, visits, and deals happen.'}</p>
        </div>
      ) : (
        <div className="stack">
          {visible.map((n) => (
            <div
              key={n.id}
              className="card card-pad"
              style={{
                borderLeft: n.readFlag ? '1px solid var(--border)' : '4px solid var(--accent)',
                background: n.readFlag ? 'var(--surface)' : '#fffdfb',
              }}
            >
              <div className="row-between">
                <div className="row" style={{ gap: '0.45rem' }}>
                  <span className="badge badge-blue">{n.sourceTopic}</span>
                  <span className="badge badge-neutral">{n.eventType}</span>
                </div>
                <span className="text-sm text-muted">{formatDateTime(n.createdAt)}</span>
              </div>
              <h3 style={{ fontFamily: 'var(--font-sans)', fontSize: '1.02rem', marginTop: '0.55rem' }}>
                {n.title}
              </h3>
              <p className="text-secondary text-sm mt-1">{n.message}</p>
              {!n.readFlag && (
                <div className="row mt-2" style={{ justifyContent: 'flex-end' }}>
                  <button type="button" className="btn btn-outline btn-sm" onClick={() => markRead(n.id)}>
                    Mark as Read
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
