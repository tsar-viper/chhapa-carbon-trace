package com.artisaneco.trace.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "trace_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TraceEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String clusterName;

    @NotBlank
    private String workshopName;

    @NotBlank
    private String dyeType;

    @Min(1)
    private double fabricMeters;

    @Min(0)
    private double electricityKwh;

    @Min(0)
    private double firewoodKg;

    private String waterSource;
    private String otherFuelType;
    private double otherFuelKg;
    private double estimatedWaterLiters;
    private double estimatedWastewaterLiters;
    private String wastewaterFate;
    private String wasteType;
    private double totalCo2Kg;
    private boolean estimatedRun;
    private boolean rspcbCompliant;
    private boolean giTagEligible;
    private boolean rips2024Eligible;
    private String guidanceSummary;
    private Instant createdAt;
}
