package com.artisaneco.trace.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TraceRequest {

    @NotBlank
    private String clusterName; // Sanganer or Bagru

    @NotBlank
    private String workshopName;

    @NotBlank
    private String dyeType; // Natural Indigo, Natural Madder, Synthetic

    @Min(1)
    private double fabricMeters;

    @Min(0)
    private double electricityKwh;

    @Min(0)
    private double firewoodKg;

    private String waterSource = "Borewell / Tanker";
    private String otherFuelType = "None";
    @Min(0)
    private double otherFuelKg = 0.0;
    @Min(0)
    private double wastewaterLiters = 0.0;
    private String wastewaterFate = "Soak pit / ETP check";
    private String wasteType = "Fabric scraps & natural residue";
    private boolean estimatedRun = true;
}
