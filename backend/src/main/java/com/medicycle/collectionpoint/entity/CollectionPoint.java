package com.medicycle.collectionpoint.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "collection_points",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name", "address"})
)
public class CollectionPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "point_id")
    private Long pointId;

    @Column(length = 50)
    private String sub;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 300)
    private String address;

    @Column(name = "phone", length = 20)
    private String call;

    @Column(nullable = false)
    private Double lat;

    @Column(nullable = false)
    private Double lng;

    @Column(nullable = false, length = 20)
    private String type;

    @Column(columnDefinition = "TEXT")
    private String memo;

    @Column(nullable = false, length = 10)
    private String status = "정상";

    protected CollectionPoint() {
    }

    private CollectionPoint(Builder builder) {
        this.sub = builder.sub;
        this.lastUpdated = builder.lastUpdated;
        this.name = builder.name;
        this.address = builder.address;
        this.call = builder.call;
        this.lat = builder.lat;
        this.lng = builder.lng;
        this.type = builder.type;
        this.memo = builder.memo;
        this.status = builder.status;
    }

    public Long getPointId() { return pointId; }
    public String getSub() { return sub; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCall() { return call; }
    public Double getLat() { return lat; }
    public Double getLng() { return lng; }
    public String getType() { return type; }
    public String getMemo() { return memo; }
    public String getStatus() { return status; }

    public void updateStatus(String status) {
        this.status = status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String sub;
        private LocalDateTime lastUpdated;
        private String name;
        private String address;
        private String call;
        private Double lat;
        private Double lng;
        private String type;
        private String memo;
        private String status = "정상";

        public Builder sub(String sub) { this.sub = sub; return this; }
        public Builder lastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder address(String address) { this.address = address; return this; }
        public Builder call(String call) { this.call = call; return this; }
        public Builder lat(Double lat) { this.lat = lat; return this; }
        public Builder lng(Double lng) { this.lng = lng; return this; }
        public Builder type(String type) { this.type = type; return this; }
        public Builder memo(String memo) { this.memo = memo; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public CollectionPoint build() { return new CollectionPoint(this); }
    }
}
