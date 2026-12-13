package com.artisaneco.trace.service;

import com.artisaneco.trace.model.TraceEntry;
import com.artisaneco.trace.model.TraceRepository;
import com.artisaneco.trace.model.TraceRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class CarbonTraceService {

    private final TraceRepository repository;

    @Value("${carbon.factors.kg-co2-per-kwh:0.82}")
    private double kgCo2PerKwh;

    @Value("${carbon.factors.kg-co2-per-kg-wood:1.55}")
    private double kgCo2PerKgWood;

    @Value("${carbon.factors.kg-co2-per-kg-coal:2.42}")
    private double kgCo2PerKgCoal;

    @Value("${carbon.factors.kg-co2-per-kg-diesel:2.68}")
    private double kgCo2PerKgDiesel;

    @Value("${carbon.factors.kg-co2-per-1000l-water:0.45}")
    private double kgCo2Per1000LWater;

    @Value("${carbon.factors.water-liters-per-meter:42.0}")
    private double waterLitersPerMeter;

    public CarbonTraceService(TraceRepository repository) {
        this.repository = repository;
    }

    public TraceEntry calculateAndSave(TraceRequest input) {
        boolean isNaturalDye = input.getDyeType() != null &&
                input.getDyeType().toLowerCase().contains("natural");

        double waterMultiplier = isNaturalDye ? 0.70 : 1.0;
        double waterLiters = input.getFabricMeters() * waterLitersPerMeter * waterMultiplier;

        double wastewaterLiters = input.getWastewaterLiters() > 0
                ? input.getWastewaterLiters()
                : waterLiters * 0.80;

        double fuelFactor = switch (input.getOtherFuelType() == null ? "" : input.getOtherFuelType().toLowerCase()) {
            case "coal" -> kgCo2PerKgCoal;
            case "diesel" -> kgCo2PerKgDiesel;
            default -> kgCo2PerKgWood;
        };

        double co2FromPower = input.getElectricityKwh() * kgCo2PerKwh;
        double co2FromWood = input.getFirewoodKg() * kgCo2PerKgWood;
        double co2FromOtherFuel = input.getOtherFuelKg() * fuelFactor;
        double co2FromWater = (waterLiters / 1000.0) * kgCo2Per1000LWater;
        double totalCo2 = Math.round((co2FromPower + co2FromWood + co2FromOtherFuel + co2FromWater) * 100.0) / 100.0;

        boolean clusterValid = "Sanganer".equalsIgnoreCase(input.getClusterName()) ||
                "Bagru".equalsIgnoreCase(input.getClusterName());

        boolean rspcb = isNaturalDye && totalCo2 <= 250.0;
        boolean giTag = clusterValid && isNaturalDye;
        boolean rips = isNaturalDye && input.getFabricMeters() >= 50.0;

        String summary = (isNaturalDye
                ? "Natural dye lowers water and chemical load; keep rinse water and firewood/fuel controlled."
                : "Synthetic dye or fuel adds higher treatment and emission load; check local discharge and fuel options.");

        TraceEntry entry = TraceEntry.builder()
                .clusterName(input.getClusterName())
                .workshopName(input.getWorkshopName())
                .dyeType(input.getDyeType())
                .fabricMeters(input.getFabricMeters())
                .electricityKwh(input.getElectricityKwh())
                .firewoodKg(input.getFirewoodKg())
                .waterSource(input.getWaterSource())
                .otherFuelType(input.getOtherFuelType())
                .otherFuelKg(input.getOtherFuelKg())
                .estimatedWaterLiters(Math.round(waterLiters * 10.0) / 10.0)
                .estimatedWastewaterLiters(Math.round(wastewaterLiters * 10.0) / 10.0)
                .wastewaterFate(input.getWastewaterFate())
                .wasteType(input.getWasteType())
                .totalCo2Kg(totalCo2)
                .estimatedRun(input.isEstimatedRun())
                .rspcbCompliant(rspcb)
                .giTagEligible(giTag)
                .rips2024Eligible(rips)
                .guidanceSummary(summary)
                .createdAt(Instant.now())
                .build();

        return repository.save(entry);
    }

    public List<TraceEntry> recentEntries() {
        return repository.findTop20ByOrderByCreatedAtDesc();
    }
}