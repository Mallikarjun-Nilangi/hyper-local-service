package com.hyperlocal.bookings.model;

import jakarta.persistence.*;

@Entity
@Table(name = "service_categories")
public class ServiceCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "base_price", nullable = false)
    private Double basePrice;

    // Constructors
    public ServiceCategory() {}

    public ServiceCategory(Long id, String name, String description, String imageUrl, Double basePrice) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.basePrice = basePrice;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Double getBasePrice() { return basePrice; }
    public void setBasePrice(Double basePrice) { this.basePrice = basePrice; }

    // Static Builder Class
    public static ServiceCategoryBuilder builder() {
        return new ServiceCategoryBuilder();
    }

    public static class ServiceCategoryBuilder {
        private Long id;
        private String name;
        private String description;
        private String imageUrl;
        private Double basePrice;

        public ServiceCategoryBuilder id(Long id) { this.id = id; return this; }
        public ServiceCategoryBuilder name(String name) { this.name = name; return this; }
        public ServiceCategoryBuilder description(String description) { this.description = description; return this; }
        public ServiceCategoryBuilder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
        public ServiceCategoryBuilder basePrice(Double basePrice) { this.basePrice = basePrice; return this; }

        public ServiceCategory build() {
            return new ServiceCategory(id, name, description, imageUrl, basePrice);
        }
    }
}
