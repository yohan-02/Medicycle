package com.medicycle.disposal.dto;

import com.medicycle.disposal.entity.DisposalGuide;
import java.util.List;

public class DisposalGuideResponse {
    private final String type;
    private final String form;
    private final List<String> steps;
    private final List<String> cautions;

    public DisposalGuideResponse(String type, String form, List<String> steps, List<String> cautions) {
        this.type = type;
        this.form = form;
        this.steps = steps;
        this.cautions = cautions;
    }

    public static DisposalGuideResponse from(DisposalGuide guide) {
        return new DisposalGuideResponse(
                guide.getType(),
                guide.getForm().toApiValue(),
                guide.getSteps(),
                guide.getCautions()
        );
    }

    public String getType() { return type; }
    public String getForm() { return form; }
    public List<String> getSteps() { return steps; }
    public List<String> getCautions() { return cautions; }
}
