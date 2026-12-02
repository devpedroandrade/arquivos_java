package org.matsim.other.Strategies;

import org.matsim.api.core.v01.Id;
import org.matsim.api.core.v01.events.PersonEntersVehicleEvent;
import org.matsim.api.core.v01.events.PersonLeavesVehicleEvent;
import org.matsim.api.core.v01.events.handler.PersonEntersVehicleEventHandler;
import org.matsim.api.core.v01.events.handler.PersonLeavesVehicleEventHandler;
import org.matsim.vehicles.Vehicle;

import java.util.HashMap;
import java.util.Map;

public class TransitOccupancyAnalyzer implements PersonEntersVehicleEventHandler, PersonLeavesVehicleEventHandler {

    private final Map<Id<Vehicle>, Integer> occupancyByVehicle = new HashMap<>();
    private int maxOccupancy = 0;
    private long occupancySum = 0;

    private long occupancyCount = 0;
    @Override
    public void handleEvent(PersonEntersVehicleEvent event) {
        occupancyByVehicle.merge(event.getVehicleId(), 1, Integer::sum);
        updateMaxOccupancy(
                event.getVehicleId()
        );
    }

    @Override
    public void handleEvent(PersonLeavesVehicleEvent event) {
        occupancyByVehicle.merge(event.getVehicleId(), -1, Integer::sum);


    }

    @Override
    public void reset(int iteration) {
        occupancyByVehicle.clear();
        maxOccupancy = 0;
    }

    public int getOccupancy(Id<Vehicle> vehicleId) {
        return occupancyByVehicle.getOrDefault(vehicleId, 0);
    }
    public int getMaxOccupancy() {

        return maxOccupancy;
    }
    private void registerOccupancy(
            Id<Vehicle> vehicleId
    ) {

        int occupancy =
                occupancyByVehicle
                        .getOrDefault(
                                vehicleId,
                                0
                        );

        occupancySum += occupancy;

        occupancyCount++;
    }
    public double getAverageOccupancy() {

        if (occupancyCount == 0) {
            return 0;
        }

        return (double) occupancySum
                / occupancyCount;
    }
    private void updateMaxOccupancy(
            Id<Vehicle> vehicleId
    ) {

        int occupancy =
                occupancyByVehicle
                        .getOrDefault(
                                vehicleId,
                                0
                        );

        maxOccupancy =
                Math.max(
                        maxOccupancy,
                        occupancy
                );
    }
}
