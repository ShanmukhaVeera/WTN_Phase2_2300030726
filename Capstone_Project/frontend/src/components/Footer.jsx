import { Link } from 'react-router-dom';
import { Building2 } from 'lucide-react';

export default function Footer() {
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer-grid">
          <div>
            <div className="row" style={{ gap: '0.55rem', marginBottom: '0.85rem' }}>
              <span className="brand-mark" style={{ background: '#2d6a4f' }}>
                <Building2 size={18} />
              </span>
              <span style={{ fontWeight: 700, fontSize: '1.12rem', color: '#fff' }}>EstateHub</span>
            </div>
            <p style={{ color: '#b7c6c0', maxWidth: 340 }}>
              Real Estate Property Management System built with React JS, Spring Boot Microservices,
              Spring Cloud Gateway, Eureka, JWT Security, MySQL, and Apache Kafka.
            </p>
          </div>
          <div>
            <h4>Discover</h4>
            <Link to="/properties?city=Vijayawada&bedrooms=2">2BHK in Vijayawada</Link>
            <Link to="/properties?listingType=SALE">Properties for Sale</Link>
            <Link to="/properties?listingType=RENT">Properties for Rent</Link>
            <Link to="/properties?propertyType=VILLA">Luxury Villas</Link>
          </div>
          <div>
            <h4>Platform</h4>
            <Link to="/register">Customer / Agent Sign Up</Link>
            <Link to="/dashboard">Agent & Customer Portal</Link>
            <Link to="/admin">Admin Dashboard</Link>
            <Link to="/architecture">Microservices Architecture</Link>
          </div>
          <div>
            <h4>Developer Tools</h4>
            <a href="http://localhost:8761" target="_blank" rel="noreferrer">Eureka Discovery (8761)</a>
            <a href="http://localhost:8090" target="_blank" rel="noreferrer">Kafka UI (8090)</a>
            <a href="http://localhost:8083/swagger-ui.html" target="_blank" rel="noreferrer">Property Swagger (8083)</a>
            <a href="http://localhost:8089/swagger-ui.html" target="_blank" rel="noreferrer">Auth Swagger (8089)</a>
          </div>
        </div>
        <div className="footer-bottom">
          <span>Capstone Project 15 — Real Estate Property Management System</span>
          <span>Spring Boot 3.3 · Spring Cloud · Kafka · MySQL · React 18</span>
        </div>
      </div>
    </footer>
  );
}
