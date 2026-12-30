package com.estatehub.property.config;

import com.estatehub.property.entity.Property;
import com.estatehub.property.entity.Property.ListingType;
import com.estatehub.property.entity.Property.PropertyStatus;
import com.estatehub.property.entity.Property.PropertyType;
import com.estatehub.property.entity.PropertyImage;
import com.estatehub.property.repository.PropertyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private final PropertyRepository repository;

    public DataInitializer(PropertyRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        // Case Study Featured Listing: 2BHK Apartment in Vijayawada
        saveProperty(
                "Modern 2BHK Apartment near Benz Circle",
                "Sunlit corner 2BHK apartment in a gated community near Benz Circle with modular kitchen, false ceiling, 24/7 power backup, lift, CCTV security, and covered car parking. Ideal for families and IT professionals.",
                PropertyType.APARTMENT, ListingType.SALE, new BigDecimal("5800000"),
                1220, 2, 2, 4, 8, "SEMI_FURNISHED", "East", 1,
                "Lift,Power Backup,Car Parking,CCTV,Gym,Children Play Area,Intercom",
                "Plot 18, Sri Sai Residency, Benz Circle Road", "Benz Circle", "Vijayawada", "Andhra Pradesh", "520010",
                16.4971, 80.6532, "Near Trendset Mall, 1 km from Ramesh Hospitals, 4 km from Vijayawada Railway Station",
                2L, "Ravi Kumar", "ravi.agent@estatehub.com", "+91-9848012345", true, true,
                "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=1200&q=80"
        );

        saveProperty(
                "Spacious 2BHK Rental Apartment in Patamata",
                "Well-ventilated 2BHK apartment available for immediate rent in peaceful Patamata locality. Walking distance to schools, supermarkets, and bus stops with balcony overlooking greenery.",
                PropertyType.APARTMENT, ListingType.RENT, new BigDecimal("18500"),
                1140, 2, 2, 2, 5, "FURNISHED", "North", 1,
                "Lift,24x7 Water,Car Parking,AC Bedrooms,Modular Kitchen,Wi-Fi Ready",
                "Flat 204, Krishna Enclave, Pantakaluva Road", "Patamata", "Vijayawada", "Andhra Pradesh", "520010",
                16.4946, 80.6648, "Near NTR Circle, 500m from Patamata High School, 1.5 km from D-Mart",
                2L, "Ravi Kumar", "ravi.agent@estatehub.com", "+91-9848012345", true, true,
                "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=1200&q=80"
        );

        saveProperty(
                "Luxury 3BHK Riverview Apartment in Labbipet",
                "Premium 3BHK apartment in prime Labbipet with spacious living room, Italian marble flooring, clubhouse access, rooftop swimming pool, and smart door lock security.",
                PropertyType.APARTMENT, ListingType.SALE, new BigDecimal("9200000"),
                1850, 3, 3, 6, 10, "FURNISHED", "East", 2,
                "Swimming Pool,Clubhouse,Gym,Power Backup,2 Car Parks,Smart Security,Lift",
                "MG Road, Opposite PVP Square, Labbipet", "Labbipet", "Vijayawada", "Andhra Pradesh", "520010",
                16.5033, 80.6480, "Opposite PVP Square Mall, 2 km from Kanaka Durga Temple Road",
                2L, "Ravi Kumar", "ravi.agent@estatehub.com", "+91-9848012345", true, true,
                "https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?auto=format&fit=crop&w=1200&q=80"
        );

        saveProperty(
                "Duplex 4BHK Villa in Gachibowli",
                "Contemporary gated-community duplex villa in Hyderabad's IT corridor featuring private landscaped garden, home theater room, solar water heating, and double-height living area.",
                PropertyType.VILLA, ListingType.SALE, new BigDecimal("24500000"),
                3200, 4, 4, 0, 2, "SEMI_FURNISHED", "North-East", 2,
                "Private Garden,Clubhouse,Swimming Pool,Solar Power,Tennis Court,24x7 Security",
                "Villa 12, Emerald Crest Villas, Financial District", "Gachibowli", "Hyderabad", "Telangana", "500032",
                17.4401, 78.3489, "3 km from ISB Hyderabad, 2 km from Outer Ring Road Exit 1",
                3L, "Priya Sharma", "priya.agent@estatehub.com", "+91-9849054321", true, true,
                "https://images.unsplash.com/photo-1613490493576-7fde63acd811?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1200&q=80"
        );

        saveProperty(
                "2BHK Gated Community Flat in Gunadala",
                "Budget-friendly newly built 2BHK flat near Eluru Road with cross ventilation, granite kitchen platform, rainwater harvesting, and easy access to railway & airport routes.",
                PropertyType.APARTMENT, ListingType.SALE, new BigDecimal("4400000"),
                1080, 2, 2, 3, 6, "UNFURNISHED", "West", 1,
                "Lift,Power Backup,Car Parking,CCTV,Rainwater Harvesting",
                "Block B, Padmavathi Heights, Gunadala", "Gunadala", "Vijayawada", "Andhra Pradesh", "520004",
                16.5180, 80.6645, "Near Gunadala Matha Shrine, 1 km from Eluru Road",
                2L, "Ravi Kumar", "ravi.agent@estatehub.com", "+91-9848012345", true, false,
                "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1505691938895-1758d7feb511?auto=format&fit=crop&w=1200&q=80"
        );

        saveProperty(
                "Cozy Studio Apartment near HITEC City",
                "Fully furnished studio apartment ideal for single professionals or corporate tenants. Includes smart TV, high-speed fiber internet, kitchenette, housekeeping, and metro access.",
                PropertyType.STUDIO, ListingType.RENT, new BigDecimal("24000"),
                580, 1, 1, 5, 9, "FURNISHED", "East", 1,
                "Wi-Fi,Housekeeping,Gym,Power Backup,Lift,CCTV",
                "Tower A, SkyLine Suites, Madhapur", "Madhapur", "Hyderabad", "Telangana", "500081",
                17.4483, 78.3915, "400m from Durgam Cheruvu Metro Station, 1.5 km from Cyber Towers",
                3L, "Priya Sharma", "priya.agent@estatehub.com", "+91-9849054321", true, false,
                "https://images.unsplash.com/photo-1536376072261-38c75010e6c9?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1493809842364-78817add7ffb?auto=format&fit=crop&w=1200&q=80"
        );

        saveProperty(
                "Sea-Facing 3BHK Apartment on Beach Road",
                "Experience serene coastal living with panoramic Bay of Bengal views from three wide balconies. Close to RK Beach, cafes, and Vizag's finest schools.",
                PropertyType.APARTMENT, ListingType.RENT, new BigDecimal("42000"),
                1950, 3, 3, 7, 12, "SEMI_FURNISHED", "East", 2,
                "Sea View,Gym,Clubhouse,Lift,Power Backup,CCTV,Covered Parking",
                "Ocean Pearl Towers, Pandurangapuram", "Beach Road", "Visakhapatnam", "Andhra Pradesh", "530003",
                17.7175, 83.3292, "200m from RK Beach, 1.5 km from VUDA Park",
                3L, "Priya Sharma", "priya.agent@estatehub.com", "+91-9849054321", true, true,
                "https://images.unsplash.com/photo-1580587771525-78b9dba3b914?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1564013799919-ab600027ffc6?auto=format&fit=crop&w=1200&q=80"
        );

        saveProperty(
                "Prime Commercial Office Space on MG Road",
                "Grade-A plug-and-play commercial floor suitable for IT teams, banks, or consultancy offices. Central AC, conference room, reception lounge, and 6 basement parking bays.",
                PropertyType.COMMERCIAL, ListingType.RENT, new BigDecimal("115000"),
                2800, 0, 2, 3, 5, "FURNISHED", "North", 6,
                "Central AC,Conference Room,Elevator,Generator Backup,Fire Safety,Parking",
                "3rd Floor, Sovereign Plaza, MG Road", "Labbipet", "Vijayawada", "Andhra Pradesh", "520010",
                16.5015, 80.6462, "Near Benz Circle Flyover, 200m from major national banks",
                2L, "Ravi Kumar", "ravi.agent@estatehub.com", "+91-9848012345", true, false,
                "https://images.unsplash.com/photo-1497366216548-37526070297c?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1497366811353-6870744d04b2?auto=format&fit=crop&w=1200&q=80"
        );

        log.info("Seeded {} sample properties including Vijayawada 2BHK apartments", repository.count());
    }

    private void saveProperty(
            String title, String desc, PropertyType pType, ListingType lType, BigDecimal price,
            int area, int beds, int baths, int floor, int totalFloors, String furnishing, String facing,
            int parking, String amenities, String address, String locality, String city, String state,
            String pincode, double lat, double lng, String landmarks, Long agentId, String agentName,
            String agentEmail, String agentPhone, boolean verified, boolean featured,
            String coverUrl, String secondUrl) {
        Property p = new Property();
        p.setTitle(title);
        p.setDescription(desc);
        p.setPropertyType(pType);
        p.setListingType(lType);
        p.setStatus(PropertyStatus.AVAILABLE);
        p.setPrice(price);
        p.setAreaSqFt(area);
        p.setBedrooms(beds);
        p.setBathrooms(baths);
        p.setFloorNumber(floor);
        p.setTotalFloors(totalFloors);
        p.setFurnishing(furnishing);
        p.setFacing(facing);
        p.setParkingSpaces(parking);
        p.setAmenities(amenities);
        p.setAddress(address);
        p.setLocality(locality);
        p.setCity(city);
        p.setState(state);
        p.setPincode(pincode);
        p.setLatitude(lat);
        p.setLongitude(lng);
        p.setLandmarks(landmarks);
        p.setAgentId(agentId);
        p.setAgentName(agentName);
        p.setAgentEmail(agentEmail);
        p.setAgentPhone(agentPhone);
        p.setVerified(verified);
        p.setFeatured(featured);

        PropertyImage img1 = new PropertyImage();
        img1.setProperty(p);
        img1.setImageUrl(coverUrl);
        img1.setFileName("external-url");
        img1.setCoverImage(true);
        p.getImages().add(img1);

        PropertyImage img2 = new PropertyImage();
        img2.setProperty(p);
        img2.setImageUrl(secondUrl);
        img2.setFileName("external-url");
        img2.setCoverImage(false);
        p.getImages().add(img2);

        repository.save(p);
    }
}
