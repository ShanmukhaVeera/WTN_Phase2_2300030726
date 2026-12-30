import { Database, ExternalLink, Layers, Server, Shield } from 'lucide-react';

const SERVICES = [
  { name: 'Discovery Server (Eureka)', port: 8761, db: '—', desc: 'Service registration & discovery', link: 'http://localhost:8761' },
  { name: 'API Gateway', port: 8088, db: '—', desc: 'Routing, CORS, global JWT validation', link: 'http://localhost:8088/actuator/health' },
  { name: 'AuthService', port: 8089, db: 'realestate_auth', desc: 'Register, Login, BCrypt, JWT, user.registered producer', link: 'http://localhost:8089/swagger-ui.html' },
  { name: 'UserService', port: 8082, db: 'realestate_users', desc: 'Customer/Agent profiles, verification, user.registered consumer', link: 'http://localhost:8082/swagger-ui.html' },
  { name: 'PropertyService', port: 8083, db: 'realestate_properties', desc: 'CRUD, image upload, transactions, property & transaction producers', link: 'http://localhost:8083/swagger-ui.html' },
  { name: 'SearchService', port: 8084, db: 'realestate_search', desc: 'JPA Specifications filtering, pagination, property.events consumer', link: 'http://localhost:8084/swagger-ui.html' },
  { name: 'EnquiryService', port: 8085, db: 'realestate_enquiries', desc: 'Property enquiries, agent replies, enquiry.events producer', link: 'http://localhost:8085/swagger-ui.html' },
  { name: 'VisitService', port: 8086, db: 'realestate_visits', desc: 'Site visit scheduling, conflict guard, visit.events producer', link: 'http://localhost:8086/swagger-ui.html' },
  { name: 'NotificationService', port: 8087, db: 'realestate_notifications', desc: 'Consumes all 5 Kafka topics, unread count & audit log', link: 'http://localhost:8087/swagger-ui.html' },
];

const TOPICS = [
  { topic: 'user.registered', producer: 'AuthService', consumers: 'UserService, NotificationService' },
  { topic: 'property.events', producer: 'PropertyService', consumers: 'SearchService, NotificationService' },
  { topic: 'enquiry.events', producer: 'EnquiryService', consumers: 'NotificationService' },
  { topic: 'visit.events', producer: 'VisitService', consumers: 'NotificationService' },
  { topic: 'transaction.events', producer: 'PropertyService', consumers: 'NotificationService' },
];

export default function ArchitecturePage() {
  return (
    <div className="container section">
      <div className="section-header">
        <div>
          <h2>Microservices Architecture</h2>
          <p>Project 15 — Real Estate Property Management System (Spring Boot 3.3 + Spring Cloud + Kafka + MySQL + React 18)</p>
        </div>
      </div>

      <div className="kpi-grid">
        <div className="kpi-card">
          <div><div className="kpi-label">Microservices</div><div className="kpi-value">9</div><div className="text-sm text-muted">7 domain + Gateway + Eureka</div></div>
          <div className="kpi-icon" style={{ background: 'var(--primary-soft)', color: 'var(--primary)' }}><Server size={20} /></div>
        </div>
        <div className="kpi-card">
          <div><div className="kpi-label">MySQL Databases</div><div className="kpi-value">7</div><div className="text-sm text-muted">Database-per-service pattern</div></div>
          <div className="kpi-icon" style={{ background: 'var(--info-bg)', color: 'var(--info)' }}><Database size={20} /></div>
        </div>
        <div className="kpi-card">
          <div><div className="kpi-label">Kafka Topics</div><div className="kpi-value">5</div><div className="text-sm text-muted">KRaft async event messaging</div></div>
          <div className="kpi-icon" style={{ background: 'var(--accent-soft)', color: 'var(--accent)' }}><Layers size={20} /></div>
        </div>
        <div className="kpi-card">
          <div><div className="kpi-label">Security</div><div className="kpi-value">JWT</div><div className="text-sm text-muted">RBAC: Customer / Agent / Admin</div></div>
          <div className="kpi-icon" style={{ background: 'var(--success-bg)', color: 'var(--success)' }}><Shield size={20} /></div>
        </div>
      </div>

      <h3 className="mb-2" style={{ fontSize: '1.3rem' }}>Service Registry & OpenAPI Links</h3>
      <div className="table-wrap mb-3">
        <table>
          <thead>
            <tr><th>Service</th><th>Port</th><th>MySQL Database</th><th>Responsibility</th><th>Endpoint</th></tr>
          </thead>
          <tbody>
            {SERVICES.map((s) => (
              <tr key={s.name}>
                <td><strong>{s.name}</strong></td>
                <td><span className="badge badge-primary">:{s.port}</span></td>
                <td style={{ fontFamily: 'monospace', fontSize: '0.84rem' }}>{s.db}</td>
                <td className="text-sm text-secondary">{s.desc}</td>
                <td>
                  <a href={s.link} target="_blank" rel="noreferrer" className="btn btn-outline btn-sm">
                    Open <ExternalLink size={13} />
                  </a>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <h3 className="mb-2" style={{ fontSize: '1.3rem' }}>Apache Kafka Event Topics</h3>
      <div className="table-wrap mb-3">
        <table>
          <thead>
            <tr><th>Topic Name</th><th>Producer</th><th>Consumers</th></tr>
          </thead>
          <tbody>
            {TOPICS.map((t) => (
              <tr key={t.topic}>
                <td><span className="badge badge-blue">{t.topic}</span></td>
                <td className="text-sm"><strong>{t.producer}</strong></td>
                <td className="text-sm text-secondary">{t.consumers}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="card card-pad stack">
        <h3 style={{ fontSize: '1.2rem' }}>Demo Accounts</h3>
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Role</th><th>Email</th><th>Password</th><th>City / Notes</th></tr>
            </thead>
            <tbody>
              <tr><td><span className="badge badge-primary">ADMIN</span></td><td>admin@estatehub.com</td><td><code>Admin@123</code></td><td>Platform verification, reindex & Kafka audit log</td></tr>
              <tr><td><span className="badge badge-accent">AGENT</span></td><td>ravi.agent@estatehub.com</td><td><code>Agent@123</code></td><td>Vijayawada (Krishna Valley Realty)</td></tr>
              <tr><td><span className="badge badge-accent">AGENT</span></td><td>priya.agent@estatehub.com</td><td><code>Agent@123</code></td><td>Hyderabad & Visakhapatnam (Deccan Prime Estates)</td></tr>
              <tr><td><span className="badge badge-green">CUSTOMER</span></td><td>arjun.customer@estatehub.com</td><td><code>Customer@123</code></td><td>Vijayawada (case study buyer/tenant)</td></tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
