package com.medicycle.recognition.vision;

import com.google.cloud.vision.v1.*;
import com.google.protobuf.ByteString;
import com.medicycle.common.ErrorCode;
import com.medicycle.exception.CustomException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Component
@Profile("!test")
public class GoogleVisionApiClient implements VisionApiClient {

    private static final List<String> PILL_KEYWORDS = List.of("pill", "tablet", "capsule", "medicine");
    private static final List<String> LIQUID_KEYWORDS = List.of("liquid", "syrup", "bottle", "fluid");
    private static final List<String> OINTMENT_KEYWORDS = List.of("ointment", "cream", "tube", "gel");
    private static final List<String> POWDER_KEYWORDS = List.of("powder", "granule", "sachet");

    @Override
    public VisionApiResult analyze(MultipartFile image) {
        try (ImageAnnotatorClient client = ImageAnnotatorClient.create()) {
            ByteString imgBytes = ByteString.copyFrom(image.getBytes());
            Image img = Image.newBuilder().setContent(imgBytes).build();
            Feature feature = Feature.newBuilder().setType(Feature.Type.LABEL_DETECTION).build();
            AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                    .addFeatures(feature)
                    .setImage(img)
                    .build();

            BatchAnnotateImagesResponse response = client.batchAnnotateImages(List.of(request));
            List<EntityAnnotation> labels = response.getResponses(0).getLabelAnnotationsList();

            return detectForm(labels);
        } catch (IOException e) {
            throw new CustomException(ErrorCode.RECOGNITION_FAILED);
        }
    }

    private VisionApiResult detectForm(List<EntityAnnotation> labels) {
        for (EntityAnnotation label : labels) {
            String desc = label.getDescription().toLowerCase();
            float score = label.getScore();

            if (matchesAny(desc, PILL_KEYWORDS)) return new VisionApiResult("pill", score);
            if (matchesAny(desc, LIQUID_KEYWORDS)) return new VisionApiResult("liquid", score);
            if (matchesAny(desc, OINTMENT_KEYWORDS)) return new VisionApiResult("ointment", score);
            if (matchesAny(desc, POWDER_KEYWORDS)) return new VisionApiResult("powder", score);
        }
        return new VisionApiResult("unknown", 0.0);
    }

    private boolean matchesAny(String text, List<String> keywords) {
        return keywords.stream().anyMatch(text::contains);
    }
}
