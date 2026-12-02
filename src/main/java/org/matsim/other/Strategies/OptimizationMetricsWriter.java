package org.matsim.other.Strategies;

import com.google.inject.Inject;

import org.matsim.api.core.v01.Scenario;

import org.matsim.core.controler.events.ShutdownEvent;
import org.matsim.core.controler.listener.ShutdownListener;

import org.matsim.pt.transitSchedule.api.TransitLine;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class OptimizationMetricsWriter
        implements ShutdownListener {

    private final Scenario scenario;

    private final StmDataProvider provider;

    private final TransitOccupancyAnalyzer occupancy;

    private final VehicleDistanceTracker distanceTracker;

   
    @Override
    public void notifyShutdown(
            ShutdownEvent event
    ) {

        try {

            FitnessMetrics metrics =
                    buildFitness();

            String outputDir =

                    event.getServices()
                            .getControlerIO()
                            .getOutputPath();

            FitnessWriter.write(
                    outputDir,
                    metrics
            );

            System.out.println(
                    "fitness.json gerado."
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
    @Inject
    public OptimizationMetricsWriter(

            Scenario scenario,

            StmDataProvider provider,

            TransitOccupancyAnalyzer occupancy,

            VehicleDistanceTracker distanceTracker

    ) {

        this.scenario = scenario;

        this.provider = provider;

        this.occupancy = occupancy;

        this.distanceTracker = distanceTracker;
    }
    private FitnessMetrics buildFitness() {

        FitnessMetrics metrics =
                new FitnessMetrics();

        /*
         * Objetivos
         */

        metrics.avgWaitTime =
                estimateAverageWaitTime();

        metrics.vehicleDistance =
                estimateVehicleDistance();

        /*
         * Restrições
         */

        metrics.avgScore =
                estimateAverageScore();

        metrics.baselineScore =
                -100.0;

        metrics.coverage =
                calculateCoverage();

        metrics.maxLoadRatio =
                calculateLoadRatio();

        metrics.activeRoutes =
                scenario
                        .getTransitSchedule()
                        .getTransitLines()
                        .size();

        metrics.maxHeadway =
                calculateMaximumHeadway();

        return metrics;
    }

    private double estimateAverageWaitTime() {

        return calculateMaximumHeadway()
                / 120.0;
    }

    private double estimateVehicleDistance() {

            return distanceTracker
                .getTotalDistanceKm();
    }

    private double estimateAverageScore() {

        try {

            Path scoreFile = Path.of(
                    scenario.getConfig()
                            .controller()
                            .getOutputDirectory(),
                    "scorestats.csv"
            );

            List<String> lines =
                    Files.readAllLines(scoreFile);

            if (lines.size() < 2) {
                return 0;
            }

            String lastLine =
                    lines.get(
                            lines.size() - 1
                    );

            String[] columns =
                    lastLine.split(";");

            /*
             * Ajustar índice após verificar
             * a estrutura do scorestats.csv
             */

            return Double.parseDouble(
                    columns[1]
                            .replace(",", ".")
            );

        } catch (Exception e) {

            e.printStackTrace();

            return 0;
        }
    }

    private double calculateCoverage() {

        int activeStops =

                scenario
                        .getTransitSchedule()
                        .getFacilities()
                        .size();

        int baselineStops =
                activeStops;

        return (double)
                activeStops
                /
                baselineStops;
    }

    private double calculateLoadRatio() {

        double avgOccupancy =
                occupancy.getAverageOccupancy();

        double vehicleCapacity = 80.0;

        return avgOccupancy
                / vehicleCapacity;
    }

    private double calculateMaximumHeadway() {

        double maxHeadway = 0;

        for (
                TransitLine line :
                scenario
                        .getTransitSchedule()
                        .getTransitLines()
                        .values()
        ) {

            maxHeadway =
                    Math.max(
                            maxHeadway,

                            HeadwayUtils
                                    .getMaximumHeadwaySeconds(
                                            line
                                    )
                    );
        }

        return maxHeadway;
    }
}