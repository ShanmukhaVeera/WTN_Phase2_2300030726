import { useRef, useState } from 'react';
import { Trash2, UploadCloud } from 'lucide-react';
import Modal from './Modal';
import { propertyApi } from '../api/services';
import { useToast } from '../context/ToastContext';
import { FALLBACK_IMAGE, extractErrorMessage, resolveImageUrl } from '../utils/format';

export default function ImageUploadModal({ property, onClose, onUpdated }) {
  const { showToast } = useToast();
  const fileRef = useRef(null);
  const [images, setImages] = useState(property.images || []);
  const [uploading, setUploading] = useState(false);

  const handleUpload = async (fileList) => {
    if (!fileList || fileList.length === 0) return;
    setUploading(true);
    try {
      const uploaded = await propertyApi.uploadImages(property.id, fileList);
      const next = [...images, ...uploaded];
      setImages(next);
      showToast(`Uploaded ${uploaded.length} image(s) successfully!`, 'success');
      onUpdated();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Image upload failed'), 'error');
    } finally {
      setUploading(false);
      if (fileRef.current) fileRef.current.value = '';
    }
  };

  const handleDelete = async (imageId) => {
    try {
      await propertyApi.deleteImage(property.id, imageId);
      setImages((prev) => prev.filter((img) => img.id !== imageId));
      showToast('Image removed', 'info');
      onUpdated();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Could not remove image'), 'error');
    }
  };

  return (
    <Modal title={`Manage Photos — ${property.title}`} onClose={onClose} maxWidth={680}>
      <div className="stack">
        <div
          onClick={() => fileRef.current?.click()}
          onDragOver={(e) => e.preventDefault()}
          onDrop={(e) => {
            e.preventDefault();
            handleUpload(e.dataTransfer.files);
          }}
          style={{
            border: '2px dashed var(--border-strong)',
            borderRadius: 'var(--radius-md)',
            padding: '2rem',
            textAlign: 'center',
            background: 'var(--surface-alt)',
            cursor: uploading ? 'wait' : 'pointer',
          }}
        >
          <UploadCloud size={32} color="var(--primary)" style={{ margin: '0 auto 0.6rem' }} />
          <p style={{ fontWeight: 600 }}>
            {uploading ? 'Uploading images...' : 'Click or drag & drop JPG, PNG, or WEBP images here'}
          </p>
          <p className="text-sm text-muted mt-1">Max 10 MB per image · Stored via PropertyService multipart API</p>
          <input
            ref={fileRef}
            type="file"
            accept=".jpg,.jpeg,.png,.webp"
            multiple
            hidden
            onChange={(e) => handleUpload(e.target.files)}
          />
        </div>

        {images.length === 0 ? (
          <div className="empty-state">No photos uploaded yet.</div>
        ) : (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(175px, 1fr))', gap: '0.85rem' }}>
            {images.map((img) => (
              <div key={img.id} className="card" style={{ overflow: 'hidden', position: 'relative' }}>
                <img
                  src={resolveImageUrl(img.imageUrl)}
                  alt={img.fileName}
                  style={{ width: '100%', height: 120, objectFit: 'cover' }}
                  onError={(e) => { e.currentTarget.src = FALLBACK_IMAGE; }}
                />
                <div className="row-between" style={{ padding: '0.45rem 0.6rem' }}>
                  <span className="badge badge-primary" style={{ fontSize: '0.65rem' }}>
                    {img.coverImage ? 'Cover' : 'Gallery'}
                  </span>
                  <button
                    type="button"
                    className="btn btn-danger btn-sm"
                    style={{ padding: '0.25rem 0.45rem' }}
                    onClick={() => handleDelete(img.id)}
                    title="Delete photo"
                  >
                    <Trash2 size={13} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </Modal>
  );
}
