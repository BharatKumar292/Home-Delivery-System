package service;

import dsa.DeliveryGraph;

/**
 * The city map used for route finding. It is a small, hand made SAMPLE map of
 * Sukkur: the distances (km) are approximate and can be changed here.
 * It is not live GPS data.
 */
public final class CityMap {

    /** The kitchen / dispatch point every delivery starts from. */
    public static final String HUB = "Delivery Hub (Military Road)";

    private CityMap() { }

    public static DeliveryGraph createDefault() {
        DeliveryGraph g = new DeliveryGraph();

        String[] places = {
            HUB, "Barrage Road", "Minara Road", "Clock Tower", "Station Road",
            "Workshop Road", "Airport Road", "IBA University", "Old Sukkur",
            "Rohri", "Shikarpur Road", "Lab-e-Mehran", "Sadhu Bela Road"
        };
        for (String place : places) g.addLocation(place);

        g.addRoad(HUB, "Clock Tower", 1.2);
        g.addRoad(HUB, "Station Road", 1.8);
        g.addRoad(HUB, "Minara Road", 2.5);
        g.addRoad("Clock Tower", "Minara Road", 1.0);
        g.addRoad("Clock Tower", "Old Sukkur", 2.2);
        g.addRoad("Station Road", "Workshop Road", 1.5);
        g.addRoad("Station Road", "Shikarpur Road", 3.0);
        g.addRoad("Minara Road", "Barrage Road", 2.0);
        g.addRoad("Minara Road", "Old Sukkur", 1.6);
        g.addRoad("Barrage Road", "Rohri", 3.5);
        g.addRoad("Barrage Road", "Lab-e-Mehran", 2.4);
        g.addRoad("Old Sukkur", "Rohri", 3.2);
        g.addRoad("Workshop Road", "Airport Road", 3.8);
        g.addRoad("Workshop Road", "IBA University", 4.5);
        g.addRoad("Shikarpur Road", "Airport Road", 2.6);
        g.addRoad("Shikarpur Road", "Sadhu Bela Road", 4.0);
        g.addRoad("Airport Road", "IBA University", 2.0);
        g.addRoad("Lab-e-Mehran", "Sadhu Bela Road", 3.0);
        g.addRoad("Lab-e-Mehran", "IBA University", 5.0);

        return g;
    }
}
