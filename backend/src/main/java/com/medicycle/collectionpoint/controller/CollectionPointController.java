package com.medicycle.collectionpoint.controller;

import com.medicycle.collectionpoint.dto.CollectionPointResponse;
import com.medicycle.collectionpoint.dto.ImportCollectionPointsResponse;
import com.medicycle.collectionpoint.service.CollectionPointService;
import com.medicycle.common.ApiResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
public class CollectionPointController {
    private final CollectionPointService service;

    public CollectionPointController(CollectionPointService service) {
        this.service = service;
    }

    @GetMapping("/api/collection-points")
    public ApiResponse<List<CollectionPointResponse>> list(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "2000") int radius,
            @RequestParam(required = false) String type
    ) {
        return ApiResponse.success(service.findNearby(lat, lng, radius, type));
    }

    @PostMapping("/api/admin/collection-points/cheongju-univ/sbiz-csv")
    public ApiResponse<ImportCollectionPointsResponse> importSbizCsv(
            @RequestParam MultipartFile file,
            @RequestParam(defaultValue = "36.6509") double lat,
            @RequestParam(defaultValue = "127.4950") double lng,
            @RequestParam(defaultValue = "2000") int radius
    ) {
        return ApiResponse.success(service.importCheongjuUniversitySbizCsv(file, lat, lng, radius));
    }
}

