package com.estatehub.property.service;

import com.estatehub.property.dto.PropertyDtos.*;
import com.estatehub.property.entity.Property;
import com.estatehub.property.entity.Property.PropertyStatus;
import com.estatehub.property.entity.PropertyImage;
import com.estatehub.property.exception.ApiException;
import com.estatehub.property.kafka.PropertyEventProducer;
import com.estatehub.property.repository.PropertyImageRepository;
import com.estatehub.property.repository.PropertyRepository;
import com.estatehub.property.repository.PropertyTransactionRepository;
import com.estatehub.property.entity.Property.ListingType;
import com.estatehub.property.entity.PropertyTransaction.TransactionStatus;
import com.estatehub.property.security.JwtAuthenticationFilter.AuthenticatedUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

@Service
public class PropertyService {

    private static final Logger log = LoggerFactory.getLogger(PropertyService.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");

    private final PropertyRepository propertyRepository;
    private final PropertyImageRepository imageRepository;
    private final PropertyTransactionRepository transactionRepository;
    private final PropertyEventProducer eventProducer;
    private final Path uploadDir;

    public PropertyService(
            PropertyRepository propertyRepository,
            PropertyImageRepository imageRepository,
            PropertyTransactionRepository transactionRepository,
            PropertyEventProducer eventProducer,
            @Value("${app.upload-dir:uploads/properties}") String uploadDir) {
        this.propertyRepository = propertyRepository;
        this.imageRepository = imageRepository;
        this.transactionRepository = transactionRepository;
        this.eventProducer = eventProducer;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize upload directory: " + this.uploadDir, ex);
        }
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> listAll() {
        return propertyRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> listFeatured() {
        return propertyRepository.findByFeaturedTrueAndStatusOrderByCreatedAtDesc(PropertyStatus.AVAILABLE)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> listByAgent(Long agentId) {
        return propertyRepository.findByAgentIdOrderByCreatedAtDesc(agentId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PropertyResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public PropertyResponse create(PropertyRequest req, AuthenticatedUser agent) {
        Property p = new Property();
        applyRequest(p, req);
        p.setAgentId(agent.userId());
        p.setAgentName(agent.fullName());
        p.setAgentEmail(agent.email());
        p.setAgentPhone(req.agentPhone());
        p.setStatus(PropertyStatus.AVAILABLE);
        p.setVerified("ADMIN".equalsIgnoreCase(agent.role()));
        p.setFeatured(false);

        if (req.initialImageUrl() != null && !req.initialImageUrl().isBlank()) {
            PropertyImage img = new PropertyImage();
            img.setProperty(p);
            img.setImageUrl(req.initialImageUrl().trim());
            img.setFileName("external-url");
            img.setCoverImage(true);
            p.getImages().add(img);
        }

        Property saved = propertyRepository.save(p);
        log.info("Created property id={} title='{}' by agentId={}", saved.getId(), saved.getTitle(), agent.userId());
        publishEvent("PROPERTY_CREATED", saved);
        return toResponse(saved);
    }

    @Transactional
    public PropertyResponse update(Long id, PropertyRequest req, AuthenticatedUser currentUser) {
        Property p = findEntity(id);
        enforceOwnerOrAdmin(p, currentUser);
        applyRequest(p, req);
        if (req.agentPhone() != null) {
            p.setAgentPhone(req.agentPhone());
        }
        Property saved = propertyRepository.save(p);
        publishEvent("PROPERTY_UPDATED", saved);
        return toResponse(saved);
    }

    @Transactional
    public PropertyResponse updateStatus(Long id, PropertyStatus status, AuthenticatedUser currentUser) {
        Property p = findEntity(id);
        enforceOwnerOrAdmin(p, currentUser);
        p.setStatus(status);
        Property saved = propertyRepository.save(p);
        publishEvent("PROPERTY_STATUS_CHANGED", saved);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id, AuthenticatedUser currentUser) {
        Property p = findEntity(id);
        enforceOwnerOrAdmin(p, currentUser);
        PropertyEvent event = buildEvent("PROPERTY_DELETED", p);
        propertyRepository.delete(p);
        eventProducer.publishPropertyEvent(event);
        log.info("Deleted property id={} by userId={}", id, currentUser.userId());
    }

    @Transactional
    public List<PropertyImageResponse> uploadImages(Long propertyId, MultipartFile[] files, AuthenticatedUser currentUser) {
        Property p = findEntity(propertyId);
        enforceOwnerOrAdmin(p, currentUser);

        if (files == null || files.length == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "At least one image file is required");
        }

        boolean hasCover = p.getImages().stream().anyMatch(PropertyImage::isCoverImage);
        List<PropertyImageResponse> uploaded = new ArrayList<>();

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;
            String originalName = StringUtils.cleanPath(Objects.requireNonNullElse(file.getOriginalFilename(), "image.jpg"));
            String ext = getExtension(originalName);
            if (!ALLOWED_EXTENSIONS.contains(ext)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Unsupported image type '." + ext + "'. Allowed: jpg, jpeg, png, webp");
            }

            String storedName = "prop-" + propertyId + "-" + UUID.randomUUID() + "." + ext;
            try {
                Path target = uploadDir.resolve(storedName).normalize();
                if (!target.startsWith(uploadDir)) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file path");
                }
                Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store image file");
            }

            PropertyImage img = new PropertyImage();
            img.setProperty(p);
            img.setFileName(storedName);
            img.setImageUrl("/api/properties/images/" + storedName);
            if (!hasCover) {
                img.setCoverImage(true);
                hasCover = true;
            }
            PropertyImage savedImg = imageRepository.save(img);
            p.getImages().add(savedImg);
            uploaded.add(toImageResponse(savedImg));
        }

        publishEvent("PROPERTY_UPDATED", p);
        return uploaded;
    }

    @Transactional
    public void deleteImage(Long propertyId, Long imageId, AuthenticatedUser currentUser) {
        Property p = findEntity(propertyId);
        enforceOwnerOrAdmin(p, currentUser);
        PropertyImage target = p.getImages().stream()
                .filter(img -> img.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Image not found"));

        if (target.getFileName() != null && !"external-url".equals(target.getFileName())) {
            try {
                Files.deleteIfExists(uploadDir.resolve(target.getFileName()).normalize());
            } catch (IOException ex) {
                log.warn("Could not delete image file {}", target.getFileName());
            }
        }
        p.getImages().remove(target);
        imageRepository.delete(target);

        if (!p.getImages().isEmpty() && p.getImages().stream().noneMatch(PropertyImage::isCoverImage)) {
            p.getImages().get(0).setCoverImage(true);
        }
        propertyRepository.save(p);
        publishEvent("PROPERTY_UPDATED", p);
    }

    public Resource loadImageAsResource(String filename) {
        try {
            Path filePath = uploadDir.resolve(filename).normalize();
            if (!filePath.startsWith(uploadDir)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file path");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Image not found: " + filename);
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid image path");
        }
    }

    @Transactional
    public PropertyResponse setVerified(Long id, boolean verified) {
        Property p = findEntity(id);
        p.setVerified(verified);
        Property saved = propertyRepository.save(p);
        publishEvent("PROPERTY_UPDATED", saved);
        return toResponse(saved);
    }

    @Transactional
    public PropertyResponse setFeatured(Long id, boolean featured) {
        Property p = findEntity(id);
        p.setFeatured(featured);
        Property saved = propertyRepository.save(p);
        publishEvent("PROPERTY_UPDATED", saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PropertyStatsResponse getStats() {
        return new PropertyStatsResponse(
                propertyRepository.count(),
                propertyRepository.countByStatus(PropertyStatus.AVAILABLE),
                propertyRepository.countByStatus(PropertyStatus.RENTED),
                propertyRepository.countByStatus(PropertyStatus.SOLD),
                propertyRepository.countByVerifiedTrue(),
                propertyRepository.countByListingType(ListingType.SALE),
                propertyRepository.countByListingType(ListingType.RENT),
                transactionRepository.countByStatus(TransactionStatus.COMPLETED),
                transactionRepository.countByStatus(TransactionStatus.ACTIVE)
        );
    }

    @Transactional(readOnly = true)
    public int publishAllForReindex() {
        List<Property> all = propertyRepository.findAll();
        all.forEach(p -> publishEvent("PROPERTY_SYNC", p));
        return all.size();
    }

    public Property findEntity(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Property not found with id: " + id));
    }

    public void markPropertyStatusInternal(Property p, PropertyStatus status) {
        p.setStatus(status);
        Property saved = propertyRepository.save(p);
        publishEvent("PROPERTY_STATUS_CHANGED", saved);
    }

    private void enforceOwnerOrAdmin(Property p, AuthenticatedUser user) {
        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.role());
        boolean isOwner = p.getAgentId().equals(user.userId());
        if (!isAdmin && !isOwner) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only manage your own property listings");
        }
    }

    private void applyRequest(Property p, PropertyRequest req) {
        p.setTitle(req.title().trim());
        p.setDescription(req.description().trim());
        p.setPropertyType(req.propertyType());
        p.setListingType(req.listingType());
        p.setPrice(req.price());
        p.setAreaSqFt(req.areaSqFt());
        p.setBedrooms(req.bedrooms());
        p.setBathrooms(req.bathrooms());
        p.setFloorNumber(req.floorNumber());
        p.setTotalFloors(req.totalFloors());
        p.setFurnishing(req.furnishing());
        p.setFacing(req.facing());
        p.setParkingSpaces(req.parkingSpaces());
        p.setAmenities(req.amenities());
        p.setAddress(req.address().trim());
        p.setLocality(req.locality().trim());
        p.setCity(req.city().trim());
        p.setState(req.state().trim());
        p.setPincode(req.pincode());
        p.setLatitude(req.latitude());
        p.setLongitude(req.longitude());
        p.setLandmarks(req.landmarks());
    }

    private void publishEvent(String eventType, Property p) {
        eventProducer.publishPropertyEvent(buildEvent(eventType, p));
    }

    private PropertyEvent buildEvent(String eventType, Property p) {
        return new PropertyEvent(
                eventType, p.getId(), p.getTitle(), p.getDescription(),
                p.getPropertyType().name(), p.getListingType().name(), p.getStatus().name(),
                p.getPrice(), p.getAreaSqFt(), p.getBedrooms(), p.getBathrooms(),
                p.getFurnishing(), p.getAmenities(), p.getAddress(), p.getLocality(),
                p.getCity(), p.getState(), p.getPincode(), p.getLatitude(), p.getLongitude(),
                p.getLandmarks(), p.getAgentId(), p.getAgentName(), p.getAgentEmail(),
                p.getAgentPhone(), p.isVerified(), p.isFeatured(), resolveCoverImage(p), Instant.now()
        );
    }

    private String resolveCoverImage(Property p) {
        if (p.getImages() == null || p.getImages().isEmpty()) return null;
        return p.getImages().stream()
                .filter(PropertyImage::isCoverImage)
                .map(PropertyImage::getImageUrl)
                .findFirst()
                .orElse(p.getImages().get(0).getImageUrl());
    }

    private String getExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        return (idx >= 0 && idx < filename.length() - 1) ? filename.substring(idx + 1).toLowerCase() : "";
    }

    private PropertyImageResponse toImageResponse(PropertyImage img) {
        return new PropertyImageResponse(img.getId(), img.getImageUrl(), img.getFileName(), img.isCoverImage(), img.getUploadedAt());
    }

    public PropertyResponse toResponse(Property p) {
        List<PropertyImageResponse> imgs = p.getImages() == null ? List.of()
                : p.getImages().stream().map(this::toImageResponse).toList();
        return new PropertyResponse(
                p.getId(), p.getTitle(), p.getDescription(), p.getPropertyType(), p.getListingType(),
                p.getStatus(), p.getPrice(), p.getAreaSqFt(), p.getBedrooms(), p.getBathrooms(),
                p.getFloorNumber(), p.getTotalFloors(), p.getFurnishing(), p.getFacing(),
                p.getParkingSpaces(), p.getAmenities(), p.getAddress(), p.getLocality(),
                p.getCity(), p.getState(), p.getPincode(), p.getLatitude(), p.getLongitude(),
                p.getLandmarks(), p.getAgentId(), p.getAgentName(), p.getAgentEmail(),
                p.getAgentPhone(), p.isVerified(), p.isFeatured(), resolveCoverImage(p),
                imgs, p.getCreatedAt(), p.getUpdatedAt()
        );
    }
}
