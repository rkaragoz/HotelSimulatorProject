package view;

import model.Area;
import model.Guest;
import model.GuestState;
import model.SimulationData;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimulationRenderer {
    private final int tileSize = 60;

    // Was eerst 60. Nu 0 zodat de layout helemaal links begint.
    private final int horizontalOffset = 0;

    private final Map<String, BufferedImage> assetCache = new HashMap<>();

    public SimulationRenderer() {
        loadAssets();
    }

    private void loadAssets() {
        String[] typesToLoad = {
                "ROOM",
                "ROOM3STAR",
                "ROOM4STAR",
                "CINEMA",
                "RESTAURANT",
                "FITNESS",
                "LOBBY",
                "RECEPTION",
                "STAIRS",
                "ELEVATOR-SHAFT",
                "ELEVATOR",
                "BACKROOMS"
        };

        for (String type : typesToLoad) {
            try {
                File file = new File("src/view/Picture/" + type.toLowerCase() + ".png");

                if (file.exists()) {
                    assetCache.put(type.toUpperCase(), ImageIO.read(file));
                    System.out.println("Geladen: " + type);
                } else {
                    System.out.println("Niet gevonden: " + file.getPath());
                }
            } catch (IOException e) {
                System.err.println("Fout bij laden: " + type);
            }
        }
    }

    public void render(Graphics2D g2, SimulationData data) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Achtergrond alleen binnen de panelgrootte.
        g2.setColor(new Color(30, 30, 30));
        g2.fillRect(0, 0, 5000, 5000);

        Area lobbyArea = null;

        // 1. Teken alle areas behalve lobby.
        // Lobby wordt apart getekend zodat hij over de elevator heen kan vallen.
        if (data.areas != null) {
            for (Area area : data.areas) {
                if (area.AreaType != null && area.AreaType.equalsIgnoreCase("LOBBY")) {
                    lobbyArea = area;
                } else {
                    drawArea(g2, area);
                }
            }
        }

        // 2. Teken elevator.
        drawElevator(g2, data);

        // 3. Teken lobby bovenop elevator.
        if (lobbyArea != null) {
            drawArea(g2, lobbyArea);
        }

        // 4. Teken gasten.
        if (data.guests != null) {
            List<Guest> guestSnapshot;

            synchronized (data.guests) {
                guestSnapshot = new ArrayList<>(data.guests.values());
            }

            for (Guest guest : guestSnapshot) {
                if (guest.state != GuestState.IN_LIFT) {
                    GuestRenderer.draw(g2, guest, horizontalOffset);
                }
            }
        }
    }

    private void drawElevator(Graphics2D g2, SimulationData data) {
        if (data.elevator == null) {
            return;
        }

        BufferedImage elevatorImg = assetCache.get("ELEVATOR");

        int elevatorWidth = 46;
        int elevatorHeight = tileSize - 10;

        int elevatorX = horizontalOffset + (tileSize / 2) - (elevatorWidth / 2);
        int elevatorY = (int) data.elevator.curY;

        if (elevatorImg != null) {
            g2.drawImage(elevatorImg, elevatorX, elevatorY, elevatorWidth, elevatorHeight, null);
        } else {
            g2.setColor(new Color(60, 120, 255));
            g2.fillRoundRect(elevatorX, elevatorY, elevatorWidth, elevatorHeight, 10, 10);
        }
    }

    private void drawArea(Graphics2D g2, Area area) {
        int[] pos = area.getPos();
        int[] dim = area.getDim();

        int x = (pos[0] * tileSize) + horizontalOffset;
        int y = pos[1] * tileSize;
        int w = dim[0] * tileSize;
        int h = dim[1] * tileSize;

        String assetKey = getAssetKeyForArea(area);

        BufferedImage img = assetCache.get(assetKey);

        if (img != null) {
            g2.drawImage(img, x, y, w, h, null);
        } else {
            drawFallback(g2, assetKey, x, y, w, h);
        }

        g2.setFont(new Font("Arial", Font.BOLD, 10));
        g2.setColor(new Color(255, 255, 255, 120));
        g2.drawString(area.AreaType, x + 5, y + 15);
    }

    private String getAssetKeyForArea(Area area) {
        String assetKey = area.AreaType.toUpperCase();

        if (assetKey.equals("ROOM")) {
            String classification = "";

            if (area.classification != null) {
                classification = area.classification.toUpperCase();
            }

            if (classification.contains("3")) {
                return "ROOM3STAR";
            }

            if (classification.contains("4")) {
                return "ROOM4STAR";
            }

            return "ROOM";
        }

        if (assetKey.contains("SCHACHT")) {
            return "ELEVATOR-SHAFT";
        }

        if (assetKey.contains("TRAP")) {
            return "STAIRS";
        }

        return assetKey;
    }

    private void drawFallback(Graphics2D g2, String assetKey, int x, int y, int w, int h) {
        if (assetKey.equals("RECEPTION")) {
            g2.setColor(new Color(255, 218, 170));
        } else if (assetKey.equals("LOBBY")) {
            g2.setColor(new Color(45, 45, 45));
        } else if (assetKey.equals("BACKROOMS")) {
            g2.setColor(new Color(70, 70, 70));
        } else if (assetKey.equals("ROOM3STAR")) {
            g2.setColor(new Color(80, 120, 90));
        } else if (assetKey.equals("ROOM4STAR")) {
            g2.setColor(new Color(120, 90, 60));
        } else {
            g2.setColor(Color.DARK_GRAY);
        }

        g2.fillRect(x, y, w, h);
    }
}