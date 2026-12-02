package org.matsim.other.Strategies;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FitnessWriter {

    public static void write(
            String outputDirectory,
            FitnessMetrics metrics
    ) {

        String json = String.format(
                """
                {
                  "objectives": {
                    "avg_wait_time": %.4f,
                    "vehicle_distance": %.4f
                  },

                  "constraints": {

                    "avg_score": %.4f,
                    "baseline_score": %.4f,

                    "coverage": %.4f,

                    "max_load_ratio": %.4f,

                    "active_routes": %d,

                    "max_headway": %.4f
                  }
                }
                """,

                metrics.avgWaitTime,
                metrics.vehicleDistance,

                metrics.avgScore,
                metrics.baselineScore,

                metrics.coverage,

                metrics.maxLoadRatio,

                metrics.activeRoutes,

                metrics.maxHeadway
        );

        try {

            Files.writeString(
                    Path.of(
                            outputDirectory,
                            "fitness.json"
                    ),
                    json
            );

            System.out.println(
                    "fitness.json criado em "
                            + outputDirectory
            );

        } catch (IOException e) {

            throw new RuntimeException(
                    "Erro criando fitness.json",
                    e
            );
        }
    }
}