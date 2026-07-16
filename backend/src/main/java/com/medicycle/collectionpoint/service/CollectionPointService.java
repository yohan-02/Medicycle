package com.medicycle.collectionpoint.service;

import com.medicycle.collectionpoint.dto.CollectionPointResponse;
import com.medicycle.collectionpoint.dto.ImportCollectionPointsResponse;
import com.medicycle.collectionpoint.entity.CollectionPoint;
import com.medicycle.collectionpoint.repository.CollectionPointRepository;
import com.medicycle.collectionpoint.util.GeoUtils;
import com.medicycle.common.ErrorCode;
import com.medicycle.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class CollectionPointService {
    private static final double DEFAULT_CHEONGJU_UNIV_LAT = 36.6509;
    private static final double DEFAULT_CHEONGJU_UNIV_LNG = 127.4950;

    private final CollectionPointRepository repository;

    public CollectionPointService(CollectionPointRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CollectionPointResponse> findNearby(double lat, double lng, int radius, String type) {
        validateCoordinates(lat, lng);
        String normalizedType = normalizeType(type);
        List<CollectionPoint> points = normalizedType == null
                ? repository.findAll()
                : repository.findByType(normalizedType);

        return points.stream()
                .map(point -> Map.entry(point, GeoUtils.distanceMeters(lat, lng, point.getLat(), point.getLng())))
                .filter(entry -> entry.getValue() <= radius)
                .sorted(Comparator.comparingLong(Map.Entry::getValue))
                .map(entry -> CollectionPointResponse.from(entry.getKey(), entry.getValue()))
                .toList();
    }

    @Transactional
    public ImportCollectionPointsResponse importCheongjuUniversitySbizCsv(
            MultipartFile file,
            double lat,
            double lng,
            int radius
    ) {
        validateCoordinates(lat, lng);
        try {
            List<Map<String, String>> rows = readSbizRows(file);
            int candidates = 0;
            int imported = 0;

            for (Map<String, String> row : rows) {
                if (!"약국".equals(value(row, "상권업종소분류명"))) {
                    continue;
                }

                double pointLat = parseDouble(value(row, "위도"));
                double pointLng = parseDouble(value(row, "경도"));
                long distance = GeoUtils.distanceMeters(lat, lng, pointLat, pointLng);
                if (distance > radius) {
                    continue;
                }

                candidates++;
                String name = value(row, "상호명");
                String address = value(row, "도로명주소");
                if (address.isBlank()) {
                    address = value(row, "지번주소");
                }

                boolean exists = repository.findByNameAndAddressAndLatAndLng(
                        name, address, pointLat, pointLng
                ).isPresent();
                if (exists) {
                    continue;
                }

                repository.save(CollectionPoint.builder()
                        .sub("Cheongju University area")
                        .lastUpdated(LocalDateTime.now())
                        .name(name)
                        .address(address)
                        .call("")
                        .lat(pointLat)
                        .lng(pointLng)
                        .type("pharmacy")
                        .memo("Sbiz pharmacy candidate; distance_m=" + distance
                                + "; medicine collection availability must be verified")
                        .status("정상")
                        .build());
                imported++;
            }

            return new ImportCollectionPointsResponse(
                    imported,
                    candidates,
                    "sbiz_store_csv",
                    "Pharmacy rows are candidates; medicine collection availability must be verified."
            );
        } catch (IOException e) {
            throw new IllegalArgumentException("CSV/ZIP 파일을 읽을 수 없습니다.", e);
        }
    }

    private List<Map<String, String>> readSbizRows(MultipartFile file) throws IOException {
        String filename = Optional.ofNullable(file.getOriginalFilename()).orElse("");
        if (filename.toLowerCase(Locale.ROOT).endsWith(".zip")) {
            return readZip(file.getInputStream());
        }
        return readCsv(file.getInputStream());
    }

    private List<Map<String, String>> readZip(InputStream inputStream) throws IOException {
        List<Map<String, String>> rows = new ArrayList<>();
        try (ZipInputStream zip = new ZipInputStream(inputStream, StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (!entry.isDirectory()
                        && entry.getName().endsWith(".csv")
                        && isChungbukCsv(entry.getName())) {
                    rows.addAll(readCsv(copyEntry(zip)));
                }
            }
        }
        return rows;
    }

    private List<Map<String, String>> readCsv(InputStream inputStream) throws IOException {
        List<Map<String, String>> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return rows;
            }
            headerLine = stripBom(headerLine);
            String[] headers = parseCsvLine(headerLine);

            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = parseCsvLine(line);
                Map<String, String> row = new HashMap<>();
                for (int i = 0; i < headers.length && i < values.length; i++) {
                    row.put(headers[i], values[i]);
                }
                rows.add(row);
            }
        }
        return rows;
    }

    private String[] parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        values.add(current.toString());
        return values.toArray(String[]::new);
    }

    private String value(Map<String, String> row, String key) {
        return row.getOrDefault(key, "").trim();
    }

    private double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return 0.0;
        }
        return Double.parseDouble(value);
    }

    private String stripBom(String value) {
        if (!value.isEmpty() && value.charAt(0) == '\uFEFF') {
            return value.substring(1);
        }
        return value;
    }

    private boolean isChungbukCsv(String entryName) {
        return entryName.contains("충북") || entryName.toLowerCase(Locale.ROOT).contains("chungbuk");
    }

    private InputStream copyEntry(ZipInputStream zip) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        zip.transferTo(output);
        return new ByteArrayInputStream(output.toByteArray());
    }

    private void validateCoordinates(double lat, double lng) {
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new CustomException(ErrorCode.INVALID_COORDINATES);
        }
    }

    private String normalizeType(String type) {
        if (type == null || type.isBlank()) {
            return null;
        }
        return "pharm".equals(type) ? "pharmacy" : type;
    }
}
