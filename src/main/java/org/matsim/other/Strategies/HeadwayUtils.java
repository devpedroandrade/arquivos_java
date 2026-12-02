package org.matsim.other.Strategies;

import org.matsim.pt.transitSchedule.api.Departure;
import org.matsim.pt.transitSchedule.api.TransitLine;
import org.matsim.pt.transitSchedule.api.TransitRoute;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HeadwayUtils {

    public static double getMaximumHeadwaySeconds(
            TransitLine line
    ) {

        double maxHeadway = 0;

        for (
                TransitRoute route :
                line.getRoutes().values()
        ) {

            List<Double> departures =
                    new ArrayList<>();

            for (
                    Departure departure :
                    route.getDepartures().values()
            ) {

                departures.add(
                        departure.getDepartureTime()
                );
            }

            departures.sort(
                    Comparator.naturalOrder()
            );

            for (
                    int i = 1;
                    i < departures.size();
                    i++
            ) {

                double headway =
                        departures.get(i)
                                - departures.get(i - 1);

                maxHeadway =
                        Math.max(
                                maxHeadway,
                                headway
                        );
            }
        }

        return maxHeadway;
    }
}