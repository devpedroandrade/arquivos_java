package org.matsim.other.Strategies;

import org.matsim.api.core.v01.Scenario;
import org.matsim.api.core.v01.events.LinkEnterEvent;
import org.matsim.api.core.v01.events.handler.LinkEnterEventHandler;
import org.matsim.api.core.v01.network.Link;
import org.matsim.vehicles.Vehicle;

import com.google.inject.Inject;

public class VehicleDistanceTracker
        implements LinkEnterEventHandler {

    private final Scenario scenario;

    private double totalDistanceMeters = 0.0;

    @Inject
    public VehicleDistanceTracker(
            Scenario scenario
    ) {
        this.scenario = scenario;
    }

    @Override
    public void handleEvent(
            LinkEnterEvent event
    ) {

        Link link =
                scenario
                        .getNetwork()
                        .getLinks()
                        .get(event.getLinkId());

        if (link == null) {
            return;
        }

        totalDistanceMeters +=
                link.getLength();
    }

    @Override
    public void reset(
            int iteration
    ) {
        totalDistanceMeters = 0.0;
    }

    public double getTotalDistanceMeters() {
        return totalDistanceMeters;
    }

    public double getTotalDistanceKm() {
        return totalDistanceMeters / 1000.0;
    }
}