package com.medicycle.disposal.entity;

import com.medicycle.common.StringListConverter;
import com.medicycle.recognition.entity.MedicineForm;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(
        name = "disposal_guides",
        uniqueConstraints = @UniqueConstraint(columnNames = {"type", "form"})
)
public class DisposalGuide {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "guide_id")
    private Long guideId;

    @Column(nullable = false, length = 20)
    private String type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MedicineForm form;

    @Convert(converter = StringListConverter.class)
    @Column(nullable = false, columnDefinition = "text")
    private List<String> steps;

    @Convert(converter = StringListConverter.class)
    @Column(nullable = false, columnDefinition = "text")
    private List<String> cautions;

    protected DisposalGuide() {}

    public Long getGuideId() { return guideId; }
    public String getType() { return type; }
    public MedicineForm getForm() { return form; }
    public List<String> getSteps() { return steps; }
    public List<String> getCautions() { return cautions; }
}
