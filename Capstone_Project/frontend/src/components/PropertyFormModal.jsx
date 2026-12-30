import { useState } from 'react';
import Modal from './Modal';
import { propertyApi } from '../api/services';
import { useToast } from '../context/ToastContext';
import {
  FURNISHING_OPTIONS,
  LISTING_TYPES,
  PROPERTY_TYPES,
  extractErrorMessage,
  prettyLabel,
} from '../utils/format';

const EMPTY_FORM = {
  title: '',
  description: '',
  propertyType: 'APARTMENT',
  listingType: 'SALE',
  price: '',
  areaSqFt: '',
  bedrooms: 2,
  bathrooms: 2,
  floorNumber: 1,
  totalFloors: 5,
  furnishing: 'SEMI_FURNISHED',
  facing: 'East',
  parkingSpaces: 1,
  amenities: 'Lift,Power Backup,Car Parking,CCTV',
  address: '',
  locality: '',
  city: 'Vijayawada',
  state: 'Andhra Pradesh',
  pincode: '',
  latitude: '',
  longitude: '',
  landmarks: '',
  agentPhone: '',
  initialImageUrl: '',
};

export default function PropertyFormModal({ initialProperty, onClose, onSaved }) {
  const isEdit = Boolean(initialProperty?.id);
  const { showToast } = useToast();
  const [submitting, setSubmitting] = useState(false);
  const [errors, setErrors] = useState({});
  const [form, setForm] = useState(() =>
    isEdit
      ? {
          title: initialProperty.title || '',
          description: initialProperty.description || '',
          propertyType: initialProperty.propertyType || 'APARTMENT',
          listingType: initialProperty.listingType || 'SALE',
          price: initialProperty.price ?? '',
          areaSqFt: initialProperty.areaSqFt ?? '',
          bedrooms: initialProperty.bedrooms ?? 2,
          bathrooms: initialProperty.bathrooms ?? 2,
          floorNumber: initialProperty.floorNumber ?? 0,
          totalFloors: initialProperty.totalFloors ?? 1,
          furnishing: initialProperty.furnishing || 'SEMI_FURNISHED',
          facing: initialProperty.facing || 'East',
          parkingSpaces: initialProperty.parkingSpaces ?? 1,
          amenities: initialProperty.amenities || '',
          address: initialProperty.address || '',
          locality: initialProperty.locality || '',
          city: initialProperty.city || '',
          state: initialProperty.state || '',
          pincode: initialProperty.pincode || '',
          latitude: initialProperty.latitude ?? '',
          longitude: initialProperty.longitude ?? '',
          landmarks: initialProperty.landmarks || '',
          agentPhone: initialProperty.agentPhone || '',
          initialImageUrl: '',
        }
      : EMPTY_FORM
  );

  const update = (field, value) => {
    setForm((prev) => ({ ...prev, [field]: value }));
    if (errors[field]) setErrors((prev) => ({ ...prev, [field]: undefined }));
  };

  const validate = () => {
    const next = {};
    if (form.title.trim().length < 5) next.title = 'Title must be at least 5 characters';
    if (form.description.trim().length < 10) next.description = 'Description must be at least 10 characters';
    if (!form.price || Number(form.price) < 1000) next.price = 'Price must be at least 1,000';
    if (!form.areaSqFt || Number(form.areaSqFt) < 100) next.areaSqFt = 'Area must be at least 100 sq ft';
    if (!form.address.trim()) next.address = 'Address is required';
    if (!form.locality.trim()) next.locality = 'Locality is required';
    if (!form.city.trim()) next.city = 'City is required';
    if (!form.state.trim()) next.state = 'State is required';
    if (form.pincode && !/^[0-9]{6}$/.test(form.pincode.trim())) next.pincode = 'Pincode must be 6 digits';
    setErrors(next);
    return Object.keys(next).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;

    const payload = {
      ...form,
      title: form.title.trim(),
      description: form.description.trim(),
      price: Number(form.price),
      areaSqFt: Number(form.areaSqFt),
      bedrooms: form.bedrooms === '' ? 0 : Number(form.bedrooms),
      bathrooms: form.bathrooms === '' ? 0 : Number(form.bathrooms),
      floorNumber: form.floorNumber === '' ? null : Number(form.floorNumber),
      totalFloors: form.totalFloors === '' ? null : Number(form.totalFloors),
      parkingSpaces: form.parkingSpaces === '' ? 0 : Number(form.parkingSpaces),
      latitude: form.latitude === '' ? null : Number(form.latitude),
      longitude: form.longitude === '' ? null : Number(form.longitude),
      pincode: form.pincode.trim(),
      initialImageUrl: form.initialImageUrl.trim() || null,
    };

    setSubmitting(true);
    try {
      const saved = isEdit
        ? await propertyApi.update(initialProperty.id, payload)
        : await propertyApi.create(payload);
      showToast(isEdit ? 'Property updated & synced via Kafka!' : 'Property listed & synced via Kafka!', 'success');
      onSaved(saved);
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to save property'), 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Modal title={isEdit ? 'Edit Property Listing' : 'Add New Property Listing'} onClose={onClose} maxWidth={780}>
      <form onSubmit={handleSubmit} className="stack">
        <div className="form-grid">
          <div className="form-group full">
            <label className="form-label">Property Title *</label>
            <input
              className="input"
              value={form.title}
              onChange={(e) => update('title', e.target.value)}
              placeholder="e.g., Spacious 2BHK Apartment in Benz Circle"
            />
            {errors.title && <span className="field-error">{errors.title}</span>}
          </div>

          <div className="form-group full">
            <label className="form-label">Description *</label>
            <textarea
              className="textarea"
              value={form.description}
              onChange={(e) => update('description', e.target.value)}
              placeholder="Describe the property highlights, ventilation, community amenities, and connectivity..."
            />
            {errors.description && <span className="field-error">{errors.description}</span>}
          </div>

          <div className="form-group">
            <label className="form-label">Property Type *</label>
            <select className="select" value={form.propertyType} onChange={(e) => update('propertyType', e.target.value)}>
              {PROPERTY_TYPES.map((t) => (
                <option key={t} value={t}>{prettyLabel(t)}</option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Listing Type *</label>
            <select className="select" value={form.listingType} onChange={(e) => update('listingType', e.target.value)}>
              {LISTING_TYPES.map((t) => (
                <option key={t} value={t}>{t === 'SALE' ? 'For Sale' : 'For Rent (Monthly)'}</option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Price (INR) *</label>
            <input
              className="input"
              type="number"
              min="1000"
              value={form.price}
              onChange={(e) => update('price', e.target.value)}
              placeholder={form.listingType === 'RENT' ? 'e.g., 18500' : 'e.g., 5800000'}
            />
            {errors.price && <span className="field-error">{errors.price}</span>}
          </div>

          <div className="form-group">
            <label className="form-label">Built-up Area (sq ft) *</label>
            <input
              className="input"
              type="number"
              min="100"
              value={form.areaSqFt}
              onChange={(e) => update('areaSqFt', e.target.value)}
              placeholder="e.g., 1220"
            />
            {errors.areaSqFt && <span className="field-error">{errors.areaSqFt}</span>}
          </div>

          <div className="form-group">
            <label className="form-label">Bedrooms (BHK)</label>
            <input className="input" type="number" min="0" max="20" value={form.bedrooms} onChange={(e) => update('bedrooms', e.target.value)} />
          </div>

          <div className="form-group">
            <label className="form-label">Bathrooms</label>
            <input className="input" type="number" min="0" max="20" value={form.bathrooms} onChange={(e) => update('bathrooms', e.target.value)} />
          </div>

          <div className="form-group">
            <label className="form-label">Furnishing</label>
            <select className="select" value={form.furnishing} onChange={(e) => update('furnishing', e.target.value)}>
              {FURNISHING_OPTIONS.map((f) => (
                <option key={f} value={f}>{prettyLabel(f)}</option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Facing / Parking</label>
            <div className="row" style={{ gap: '0.5rem', flexWrap: 'nowrap' }}>
              <input className="input" value={form.facing} onChange={(e) => update('facing', e.target.value)} placeholder="East" />
              <input className="input" type="number" min="0" value={form.parkingSpaces} onChange={(e) => update('parkingSpaces', e.target.value)} placeholder="Parking" style={{ width: 95 }} />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Floor / Total Floors</label>
            <div className="row" style={{ gap: '0.5rem', flexWrap: 'nowrap' }}>
              <input className="input" type="number" value={form.floorNumber} onChange={(e) => update('floorNumber', e.target.value)} placeholder="Floor" />
              <input className="input" type="number" value={form.totalFloors} onChange={(e) => update('totalFloors', e.target.value)} placeholder="Total" />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Contact Phone</label>
            <input className="input" value={form.agentPhone} onChange={(e) => update('agentPhone', e.target.value)} placeholder="+91-9848012345" />
          </div>

          <div className="form-group full">
            <label className="form-label">Street Address *</label>
            <input className="input" value={form.address} onChange={(e) => update('address', e.target.value)} placeholder="Plot 18, Sri Sai Residency, Benz Circle Road" />
            {errors.address && <span className="field-error">{errors.address}</span>}
          </div>

          <div className="form-group">
            <label className="form-label">Locality *</label>
            <input className="input" value={form.locality} onChange={(e) => update('locality', e.target.value)} placeholder="Benz Circle" />
            {errors.locality && <span className="field-error">{errors.locality}</span>}
          </div>

          <div className="form-group">
            <label className="form-label">City *</label>
            <input className="input" value={form.city} onChange={(e) => update('city', e.target.value)} placeholder="Vijayawada" />
            {errors.city && <span className="field-error">{errors.city}</span>}
          </div>

          <div className="form-group">
            <label className="form-label">State *</label>
            <input className="input" value={form.state} onChange={(e) => update('state', e.target.value)} placeholder="Andhra Pradesh" />
            {errors.state && <span className="field-error">{errors.state}</span>}
          </div>

          <div className="form-group">
            <label className="form-label">Pincode</label>
            <input className="input" value={form.pincode} onChange={(e) => update('pincode', e.target.value)} placeholder="520010" maxLength={6} />
            {errors.pincode && <span className="field-error">{errors.pincode}</span>}
          </div>

          <div className="form-group">
            <label className="form-label">Latitude (for map)</label>
            <input className="input" type="number" step="any" value={form.latitude} onChange={(e) => update('latitude', e.target.value)} placeholder="16.4971" />
          </div>

          <div className="form-group">
            <label className="form-label">Longitude (for map)</label>
            <input className="input" type="number" step="any" value={form.longitude} onChange={(e) => update('longitude', e.target.value)} placeholder="80.6532" />
          </div>

          <div className="form-group full">
            <label className="form-label">Nearby Landmarks</label>
            <input className="input" value={form.landmarks} onChange={(e) => update('landmarks', e.target.value)} placeholder="Near Trendset Mall, 1 km from Hospital..." />
          </div>

          <div className="form-group full">
            <label className="form-label">Amenities (comma-separated)</label>
            <input className="input" value={form.amenities} onChange={(e) => update('amenities', e.target.value)} placeholder="Lift,Power Backup,Car Parking,CCTV,Gym" />
          </div>

          {!isEdit && (
            <div className="form-group full">
              <label className="form-label">Initial Cover Image URL (optional — you can also upload files after saving)</label>
              <input className="input" value={form.initialImageUrl} onChange={(e) => update('initialImageUrl', e.target.value)} placeholder="https://images.unsplash.com/..." />
            </div>
          )}
        </div>

        <div className="row" style={{ justifyContent: 'flex-end', marginTop: '0.5rem' }}>
          <button type="button" className="btn btn-outline" onClick={onClose}>
            Cancel
          </button>
          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Saving...' : isEdit ? 'Update Listing' : 'Publish Listing'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
