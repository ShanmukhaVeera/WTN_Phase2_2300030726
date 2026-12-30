import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ArrowRight,
  BadgeCheck,
  Building2,
  CalendarClock,
  MapPin,
  MessageSquareMore,
  Search,
  Sparkles,
} from 'lucide-react';
import { propertyApi, searchApi } from '../api/services';
import PropertyCard from '../components/PropertyCard';

const HERO_IMAGE =
  'https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1200&q=80';

export default function HomePage() {
  const navigate = useNavigate();
  const [featured, setFeatured] = useState([]);
  const [cities, setCities] = useState([]);
  const [loading, setLoading] = useState(true);
  const [keyword, setKeyword] = useState('2BHK');
  const [city, setCity] = useState('Vijayawada');
  const [listingType, setListingType] = useState('');

  useEffect(() => {
    let active = true;
    Promise.allSettled([propertyApi.featured(), searchApi.cities()]).then(([featRes, cityRes]) => {
      if (!active) return;
      if (featRes.status === 'fulfilled') setFeatured(featRes.value.slice(0, 6));
      if (cityRes.status === 'fulfilled') setCities(cityRes.value);
      setLoading(false);
    });
    return () => { active = false; };
  }, []);

  const handleSearch = (e) => {
    e.preventDefault();
    const params = new URLSearchParams();
    if (keyword.trim()) params.set('keyword', keyword.trim());
    if (city.trim()) params.set('city', city.trim());
    if (listingType) params.set('listingType', listingType);
    navigate(`/properties?${params.toString()}`);
  };

  return (
    <>
      <section className="hero">
        <div className="container hero-grid">
          <div>
            <span className="hero-eyebrow">
              <Sparkles size={14} /> Project 15 · Real Estate Property Management
            </span>
            <h1>
              Discover verified homes across <span>Vijayawada</span> & beyond.
            </h1>
            <p className="hero-subtitle">
              Connect directly with verified property owners and agents. Search apartments, villas,
              and commercial spaces, explore location landmarks, submit enquiries, and schedule site
              visits seamlessly.
            </p>

            <form className="hero-search" onSubmit={handleSearch}>
              <input
                className="input"
                style={{ border: 'none', background: 'var(--surface-alt)' }}
                placeholder="Search e.g. 2BHK apartment..."
                value={keyword}
                onChange={(e) => setKeyword(e.target.value)}
              />
              <input
                className="input"
                style={{ border: 'none', background: 'var(--surface-alt)' }}
                placeholder="City (e.g. Vijayawada)"
                value={city}
                onChange={(e) => setCity(e.target.value)}
              />
              <select
                className="select"
                style={{ border: 'none', background: 'var(--surface-alt)' }}
                value={listingType}
                onChange={(e) => setListingType(e.target.value)}
              >
                <option value="">Buy or Rent</option>
                <option value="SALE">Buy</option>
                <option value="RENT">Rent</option>
              </select>
              <button type="submit" className="btn btn-primary">
                <Search size={16} /> Search
              </button>
            </form>

            <div className="city-chips">
              <button
                type="button"
                className="city-chip"
                onClick={() => navigate('/properties?city=Vijayawada&propertyType=APARTMENT&bedrooms=2')}
              >
                Case Study: 2BHK in Vijayawada
              </button>
              {cities.slice(0, 4).map((c) => (
                <button
                  key={c.city}
                  type="button"
                  className="city-chip"
                  onClick={() => navigate(`/properties?city=${encodeURIComponent(c.city)}`)}
                >
                  <MapPin size={12} style={{ display: 'inline', marginRight: 4 }} />
                  {c.city} ({c.count})
                </button>
              ))}
            </div>
          </div>

          <div className="hero-visual">
            <img src={HERO_IMAGE} alt="Modern residential property" />
            <div className="hero-float-card">
              <div>
                <div className="row" style={{ gap: '0.35rem', marginBottom: '0.2rem' }}>
                  <BadgeCheck size={16} color="var(--success)" />
                  <span style={{ fontWeight: 700, fontSize: '0.92rem' }}>Verified Gated Communities</span>
                </div>
                <p className="text-sm text-muted">Instant Kafka notifications on enquiries & site visits</p>
              </div>
              <Link to="/properties" className="btn btn-accent btn-sm">
                Explore
              </Link>
            </div>
          </div>
        </div>
      </section>

      <section className="section">
        <div className="container">
          <div className="section-header">
            <div>
              <h2>Featured Properties</h2>
              <p>Handpicked, admin-verified listings ready for enquiries and site visits.</p>
            </div>
            <Link to="/properties" className="btn btn-outline">
              View All Listings <ArrowRight size={16} />
            </Link>
          </div>

          {loading ? (
            <div className="empty-state">
              <div className="spinner" />
              <p>Loading featured listings from PropertyService...</p>
            </div>
          ) : featured.length === 0 ? (
            <div className="empty-state">
              <Building2 size={32} style={{ margin: '0 auto 0.6rem', opacity: 0.5 }} />
              <p>Start the backend microservices (Gateway 8088, PropertyService 8083) to display live listings.</p>
              <Link to="/architecture" className="btn btn-primary btn-sm mt-2">
                View Setup & Architecture
              </Link>
            </div>
          ) : (
            <div className="property-grid">
              {featured.map((prop) => (
                <PropertyCard key={prop.id} property={prop} />
              ))}
            </div>
          )}
        </div>
      </section>

      <section className="section" style={{ background: 'var(--surface-alt)', borderTop: '1px solid var(--border)', borderBottom: '1px solid var(--border)' }}>
        <div className="container">
          <div className="section-header">
            <div>
              <h2>End-to-End Case Study Workflow</h2>
              <p>Customer searches for a 2BHK apartment in Vijayawada, views location details, and schedules a site visit.</p>
            </div>
          </div>

          <div className="kpi-grid" style={{ marginBottom: 0 }}>
            <div className="card card-pad stack">
              <div className="kpi-icon" style={{ background: 'var(--primary-soft)', color: 'var(--primary)' }}>
                <Search size={20} />
              </div>
              <h3 style={{ fontSize: '1.1rem' }}>1. Search & Filter</h3>
              <p className="text-sm text-secondary">
                Query SearchService by keyword, city, locality, property type, BHK, furnishing, and budget range.
              </p>
            </div>
            <div className="card card-pad stack">
              <div className="kpi-icon" style={{ background: 'var(--accent-soft)', color: 'var(--accent)' }}>
                <MapPin size={20} />
              </div>
              <h3 style={{ fontSize: '1.1rem' }}>2. Location Details</h3>
              <p className="text-sm text-secondary">
                Explore photo galleries, nearby landmarks, floor specs, amenities, and interactive OpenStreetMap coordinates.
              </p>
            </div>
            <div className="card card-pad stack">
              <div className="kpi-icon" style={{ background: 'var(--info-bg)', color: 'var(--info)' }}>
                <MessageSquareMore size={20} />
              </div>
              <h3 style={{ fontSize: '1.1rem' }}>3. Send Enquiry</h3>
              <p className="text-sm text-secondary">
                Ask the agent questions directly. EnquiryService emits a Kafka event to alert the agent instantly.
              </p>
            </div>
            <div className="card card-pad stack">
              <div className="kpi-icon" style={{ background: 'var(--success-bg)', color: 'var(--success)' }}>
                <CalendarClock size={20} />
              </div>
              <h3 style={{ fontSize: '1.1rem' }}>4. Schedule Site Visit</h3>
              <p className="text-sm text-secondary">
                Pick an available date & slot with conflict detection. Agents confirm, reschedule, or close deals into rentals/sales.
              </p>
            </div>
          </div>
        </div>
      </section>
    </>
  );
}
