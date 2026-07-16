package com.medicycle.collectionpoint.dto;

import com.medicycle.collectionpoint.entity.CollectionPoint;

public class CollectionPointResponse {
    private final Long pointId;
    private final String name;
    private final String type;
    private final Double lat;
    private final Double lng;
    private final Long distanceMeters;
    private final String operatingHours;
    private final String status;
    private final String address;
    private final String memo;

    public CollectionPointResponse(
            Long pointId,
            String name,
            String type,
            Double lat,
            Double lng,
            Long distanceMeters,
            String operatingHours,
            String status,
            String address,
            String memo
    ) {
        this.pointId = pointId;
        this.name = name;
        this.type = type;
        this.lat = lat;
        this.lng = lng;
        this.distanceMeters = distanceMeters;
        this.operatingHours = operatingHours;
        this.status = status;
        this.address = address;
        this.memo = memo;
    }

    public static CollectionPointResponse from(CollectionPoint point, long distanceMeters) {
        String operatingHours = point.getCall() == null || point.getCall().isBlank()
                ? "전화 확인 필요"
                : "전화 확인 필요 (" + point.getCall() + ")";
        return new CollectionPointResponse(
                point.getPointId(),
                point.getName(),
                point.getType(),
                point.getLat(),
                point.getLng(),
                distanceMeters,
                operatingHours,
                point.getStatus(),
                point.getAddress(),
                point.getMemo()
        );
    }

    public Long getPointId() { return pointId; }
    public String getName() { return name; }
    public String getType() { return type; }
    public Double getLat() { return lat; }
    public Double getLng() { return lng; }
    public Long getDistanceMeters() { return distanceMeters; }
    public String getOperatingHours() { return operatingHours; }
    public String getStatus() { return status; }
    public String getAddress() { return address; }
    public String getMemo() { return memo; }
}

