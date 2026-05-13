package model;

import java.util.ArrayList;
import java.util.List;

public class Elevator {
    public double curX;
    public double curY;
    public int targetFloor;
    public boolean isMoving;
    public int maxCapacity = 10;
    public List<Guest> passengers = new ArrayList<>();

    private final int tile = 60;
    private final double speed = 2.0;

    public int minFloor = 1;
    public int maxFloor = 1;

    // Wachten op elke verdieping
    private final int waitTicksPerFloor = 60; // ongeveer 1 seconde bij 60 FPS
    private int waitTicksRemaining = 0;
    private int lastArrivedFloor = -1;

    public Elevator(double startX, double startY) {
        this.curX = startX;
        this.curY = startY;
        this.targetFloor = (int) (startY / tile);
        this.isMoving = false;
        this.lastArrivedFloor = this.targetFloor;
    }

    public void setBounds(int minFloor, int maxFloor) {
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;

        if (targetFloor < minFloor) {
            targetFloor = minFloor;
        }

        if (targetFloor > maxFloor) {
            targetFloor = maxFloor;
        }

        double minY = minFloor * tile;
        double maxY = maxFloor * tile;

        if (curY < minY) {
            curY = minY;
        }

        if (curY > maxY) {
            curY = maxY;
        }

        lastArrivedFloor = getCurrentFloor();
    }

    public void setTargetFloor(int floor) {
        if (floor < minFloor) {
            targetFloor = minFloor;
        } else if (floor > maxFloor) {
            targetFloor = maxFloor;
        } else {
            targetFloor = floor;
        }
    }

    public int getCurrentFloor() {
        return (int) Math.round(curY / tile);
    }

    public boolean isWaiting() {
        return waitTicksRemaining > 0;
    }

    public void update() {
        clampTargetFloor();

        // Als de lift wacht op een verdieping, tijdelijk niet bewegen.
        if (waitTicksRemaining > 0) {
            waitTicksRemaining--;
            isMoving = false;
            updatePassengerPositions();
            return;
        }

        double targetY = targetFloor * tile;

        if (Math.abs(curY - targetY) > speed) {
            isMoving = true;

            if (curY < targetY) {
                curY += speed;
            } else {
                curY -= speed;
            }
        } else {
            curY = targetY;
            isMoving = false;

            int arrivedFloor = getCurrentFloor();

            // Alleen wachten als de lift net op een nieuwe floor is aangekomen.
            if (arrivedFloor != lastArrivedFloor) {
                waitTicksRemaining = waitTicksPerFloor;
                lastArrivedFloor = arrivedFloor;
            }
        }

        clampCurrentY();
        updatePassengerPositions();
    }

    private void clampTargetFloor() {
        if (targetFloor < minFloor) {
            targetFloor = minFloor;
        }

        if (targetFloor > maxFloor) {
            targetFloor = maxFloor;
        }
    }

    private void clampCurrentY() {
        double minY = minFloor * tile;
        double maxY = maxFloor * tile;

        if (curY < minY) {
            curY = minY;
            isMoving = false;
        }

        if (curY > maxY) {
            curY = maxY;
            isMoving = false;
        }
    }

    private void updatePassengerPositions() {
        for (Guest guest : passengers) {
            guest.y = this.curY;
            guest.x = this.curX + 5;
        }
    }
}