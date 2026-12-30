import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { ChevronLeft, ChevronRight, RotateCcw, Search, SlidersHorizontal } from 'lucide-react';
import { searchApi } from '../api/services';
import PropertyCard from '../components/PropertyCard';
import { FURNISHING_OPTIONS, LISTING_TYPES, PROPERTY_TYPES, prettyLabel } from '../utils/format';

const DEFAULT_FILTERS = {
  keyword: '',
  city: '',
  locality: '',
  propertyType: '',
  listingType: '',
  status: 'AVAILABLE',
  bedrooms: '',
  minPrice: '',
  maxPrice: '',
  furnishing: '',
  sortBy: 'newest',
  page: 0,
  size: 9,
};

export default function PropertiesPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [filters, setFilters] = useState(() => ({
    ...DEFAULT_FILTERS,
    keyword: searchParams.get('keyword') || '',
    city: searchParams.get('city') || '',
    propertyType: searchParams.get('propertyType') || '',
    listingType: searchParams.get('listingType') || '',
    bedrooms: searchParams.get('bedrooms') || '',
  }));
  const [result, setResult] = useState({ content: [], page: 0, totalElements: 0, totalPages: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showAdvanced, setShowAdvanced] = useState(false);

  const runSearch = useCallback(async (activeFilters) => {
    setLoading(true);
    setError('');
    try {
      const data = await searchApi.search(activeFilters);
      setResult(data);
    } catch {
      setError('Unable to reach SearchService via API Gateway (http://localhost:8088/api/search).');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    runSearch(filters);
  }, [filters, runSearch]);

  const update = (key, value) => {
    setFilters((prev) => ({ ...prev, [key]: value, page: key === 'page' ? value : 0 }));
  };

  const resetFilters = () => {
    setFilters(DEFAULT_FILTERS);
    setSearchParams({});
  };

  return (
    <div className="container section">
      <div className="section-header">
        <div>
          <h2>Explore Properties</h2>
          <p>
            {loading ? 'Searching...' : `${result.totalElements} matching listing${result.totalElements === 1 ? '' : 's'} found`}
          </p>
        </div>
        <div className="row">
          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={() => setShowAdvanced((s) => !s)}
          >
            <SlidersHorizontal size={15} /> {showAdvanced ? 'Hide' : 'More'} Filters
          </button>
          <button type="button" className="btn btn-ghost btn-sm" onClick={resetFilters}>
            <RotateCcw size={15} /> Reset
          </button>
        </div>
      </div>

      <div className="filter-bar stack">
        <div className="filter-grid">
          <div style={{ position: 'relative' }}>
            <Search size={16} style={{ position: 'absolute', left: 11, top: 12, color: 'var(--ink-muted)' }} />
            <input
              className="input"
              style={{ paddingLeft: 34 }}
              placeholder="Keyword (2BHK, riverview, metro...)"
              value={filters.keyword}
              onChange={(e) => update('keyword', e.target.value)}
            />
          </div>
          <input
            className="input"
            placeholder="City (e.g., Vijayawada)"
            value={filters.city}
            onChange={(e) => update('city', e.target.value)}
          />
          <select className="select" value={filters.listingType} onChange={(e) => update('listingType', e.target.value)}>
            <option value="">All Listing Types</option>
            {LISTING_TYPES.map((t) => (
              <option key={t} value={t}>For {prettyLabel(t)}</option>
            ))}
          </select>
          <select className="select" value={filters.propertyType} onChange={(e) => update('propertyType', e.target.value)}>
            <option value="">All Property Types</option>
            {PROPERTY_TYPES.map((t) => (
              <option key={t} value={t}>{prettyLabel(t)}</option>
            ))}
          </select>
          <select className="select" value={filters.bedrooms} onChange={(e) => update('bedrooms', e.target.value)}>
            <option value="">Any BHK</option>
            <option value="1">1+ BHK</option>
            <option value="2">2+ BHK</option>
            <option value="3">3+ BHK</option>
            <option value="4">4+ BHK</option>
          </select>
        </div>

        {showAdvanced && (
          <div className="filter-grid" style={{ paddingTop: '0.75rem', borderTop: '1px solid var(--border)' }}>
            <input
              className="input"
              placeholder="Locality (e.g., Benz Circle)"
              value={filters.locality}
              onChange={(e) => update('locality', e.target.value)}
            />
            <select className="select" value={filters.furnishing} onChange={(e) => update('furnishing', e.target.value)}>
              <option value="">Any Furnishing</option>
              {FURNISHING_OPTIONS.map((f) => (
                <option key={f} value={f}>{prettyLabel(f)}</option>
              ))}
            </select>
            <input
              className="input"
              type="number"
              min="0"
              placeholder="Min Price (INR)"
              value={filters.minPrice}
              onChange={(e) => update('minPrice', e.target.value)}
            />
            <input
              className="input"
              type="number"
              min="0"
              placeholder="Max Price (INR)"
              value={filters.maxPrice}
              onChange={(e) => update('maxPrice', e.target.value)}
            />
            <select className="select" value={filters.status} onChange={(e) => update('status', e.target.value)}>
              <option value="AVAILABLE">Available Only</option>
              <option value="ALL">All Statuses</option>
              <option value="UNDER_OFFER">Under Offer</option>
              <option value="RENTED">Rented</option>
              <option value="SOLD">Sold</option>
            </select>
          </div>
        )}

        <div className="row-between" style={{ paddingTop: '0.35rem' }}>
          <div className="row" style={{ gap: '0.45rem' }}>
            <button
              type="button"
              className="city-chip"
              onClick={() => setFilters({ ...DEFAULT_FILTERS, city: 'Vijayawada', propertyType: 'APARTMENT', bedrooms: '2' })}
            >
              2BHK in Vijayawada
            </button>
            <button
              type="button"
              className="city-chip"
              onClick={() => setFilters({ ...DEFAULT_FILTERS, city: 'Hyderabad', listingType: 'SALE' })}
            >
              Hyderabad Sale
            </button>
            <button
              type="button"
              className="city-chip"
              onClick={() => setFilters({ ...DEFAULT_FILTERS, listingType: 'RENT' })}
            >
              Rentals
            </button>
          </div>
          <div className="row" style={{ gap: '0.5rem' }}>
            <span className="text-sm text-muted">Sort by:</span>
            <select
              className="select"
              style={{ width: 'auto', padding: '0.38rem 0.65rem' }}
              value={filters.sortBy}
              onChange={(e) => update('sortBy', e.target.value)}
            >
              <option value="newest">Newest Indexed</option>
              <option value="priceAsc">Price: Low to High</option>
              <option value="priceDesc">Price: High to Low</option>
              <option value="areaDesc">Area: Largest First</option>
            </select>
          </div>
        </div>
      </div>

      {error ? (
        <div className="empty-state">
          <p className="text-danger" style={{ fontWeight: 600 }}>{error}</p>
        </div>
      ) : loading ? (
        <div className="empty-state">
          <div className="spinner" />
          <p>Searching properties...</p>
        </div>
      ) : result.content.length === 0 ? (
        <div className="empty-state">
          <p style={{ fontWeight: 600, marginBottom: '0.35rem' }}>No properties match your filters.</p>
          <p className="text-sm mb-2">Try clearing some filters or switching status to "All Statuses".</p>
          <button type="button" className="btn btn-primary btn-sm" onClick={resetFilters}>
            Reset Filters
          </button>
        </div>
      ) : (
        <>
          <div className="property-grid">
            {result.content.map((p) => (
              <PropertyCard key={p.id} property={p} />
            ))}
          </div>

          {result.totalPages > 1 && (
            <div className="row" style={{ justifyContent: 'center', marginTop: '2rem' }}>
              <button
                type="button"
                className="btn btn-outline btn-sm"
                disabled={result.page <= 0}
                onClick={() => update('page', result.page - 1)}
              >
                <ChevronLeft size={16} /> Previous
              </button>
              <span className="text-sm text-secondary" style={{ fontWeight: 600 }}>
                Page {result.page + 1} of {result.totalPages}
              </span>
              <button
                type="button"
                className="btn btn-outline btn-sm"
                disabled={result.page + 1 >= result.totalPages}
                onClick={() => update('page', result.page + 1)}
              >
                Next <ChevronRight size={16} />
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
