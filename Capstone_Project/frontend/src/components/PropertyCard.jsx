import { Link } from 'react-router-dom';
import { BadgeCheck, Bath, BedDouble, MapPin, Maximize2, Star } from 'lucide-react';
import { FALLBACK_IMAGE, formatINR, prettyLabel, resolveImageUrl } from '../utils/format';

export default function PropertyCard({ property }) {
  const id = property.id || property.propertyId;
  const imgUrl = resolveImageUrl(property.coverImageUrl || property.images?.[0]?.imageUrl);

  return (
    <Link to={`/properties/${id}`} className="property-card">
      <div className="property-media">
        <img
          src={imgUrl}
          alt={property.title}
          loading="lazy"
          onError={(e) => {
            e.currentTarget.src = FALLBACK_IMAGE;
          }}
        />
        <div className="property-badges">
          <div className="row" style={{ gap: '0.35rem' }}>
            <span className={`badge ${property.listingType === 'RENT' ? 'badge-accent' : 'badge-primary'}`}>
              For {property.listingType}
            </span>
            {property.status && property.status !== 'AVAILABLE' && (
              <span className="badge badge-amber">{prettyLabel(property.status)}</span>
            )}
          </div>
          <div className="row" style={{ gap: '0.3rem' }}>
            {property.featured && (
              <span className="badge badge-amber" title="Featured">
                <Star size={11} fill="currentColor" /> Featured
              </span>
            )}
            {property.verified && (
              <span className="badge badge-green" title="Verified by Admin">
                <BadgeCheck size={12} /> Verified
              </span>
            )}
          </div>
        </div>
      </div>

      <div className="property-body">
        <div className="property-price">
          <span>{formatINR(property.price, property.listingType)}</span>
          {property.listingType === 'RENT' && <small>/ month</small>}
        </div>
        <h3 className="property-title">{property.title}</h3>
        <div className="property-location">
          <MapPin size={14} />
          <span>
            {property.locality}, {property.city}
          </span>
        </div>

        <div className="property-specs">
          {property.bedrooms > 0 && (
            <span className="spec-item">
              <BedDouble size={14} /> {property.bedrooms} BHK
            </span>
          )}
          {property.bathrooms > 0 && (
            <span className="spec-item">
              <Bath size={14} /> {property.bathrooms} Bath
            </span>
          )}
          <span className="spec-item">
            <Maximize2 size={13} /> {Number(property.areaSqFt || 0).toLocaleString('en-IN')} sq ft
          </span>
          <span className="spec-item" style={{ marginLeft: 'auto', color: 'var(--primary)' }}>
            {prettyLabel(property.propertyType)}
          </span>
        </div>
      </div>
    </Link>
  );
}
