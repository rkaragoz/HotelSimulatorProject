package model;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class SimulationData {
    public List<Area> areas;
    public Elevator elevator;
    public Map<Integer, Guest> guests;
    public Map<Integer, Queue<Guest>> floorQueues;

    private final int tileSize = 60;

    public SimulationData(List<Area> areas, List<Service> services, int capacity) {
        this.areas = areas;
        this.guests = new HashMap<>();
        this.floorQueues = new HashMap<>();

        for (Area area : areas) {
            int floorY = area.getPos()[1];
            floorQueues.putIfAbsent(floorY, new LinkedList<>());
        }

        int shaftTopFloor = 1;
        int shaftBottomFloor = 1;

        for (Area area : areas) {
            if (area.AreaType != null && area.AreaType.equalsIgnoreCase("LIFTSCHACHT")) {
                int[] pos = area.getPos();
                int[] dim = area.getDim();

                shaftTopFloor = pos[1];
                shaftBottomFloor = pos[1] + dim[1] - 1;
                break;
            }
        }

        // De lobby/pickup zit 1 blok onder de liftschacht.
        int lobbyPickupFloor = shaftBottomFloor + 1;

        double startX = 0.0;
        double startY = lobbyPickupFloor * tileSize;

        this.elevator = new Elevator(startX, startY);
        this.elevator.maxCapacity = capacity;

        // Bovenkant blijft de bovenkant van de liftschacht.
        // Onderkant mag 1 blok lager, zodat de lift gasten in de lobby kan ophalen.
        this.elevator.setBounds(shaftTopFloor, lobbyPickupFloor);
        this.elevator.setTargetFloor(lobbyPickupFloor);
    }

    public int getGuestCount() {
        return guests.size();
    }

    public List<Area> getAreas() {
        return areas;
    }

    public Map<Integer, Guest> getGuests() {
        return guests;
    }

    public Map<Integer, Queue<Guest>> getFloorQueues() {
        return floorQueues;
    }
}