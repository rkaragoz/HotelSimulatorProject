package controller;

import model.Area;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class layoutGenerator {
    private int roomCounter = 1;

    public List<Area> generateLayout(String fileName) {
        List<Area> areas = new ArrayList<>();
        roomCounter = 1;

        try {
            File file = new File("src/" + fileName);

            if (!file.exists()) {
                file = new File(fileName);
            }

            if (!file.exists()) {
                System.err.println("FOUT: " + fileName + " niet gevonden!");
                return areas;
            }

            String content = new String(Files.readAllBytes(file.toPath()));
            String[] parts = content.split("\\{");

            int maxGridX = 0;
            int maxGridY = 0;

            for (String p : parts) {
                if (!p.contains("AreaType")) {
                    continue;
                }

                Area area = new Area();
                area.AreaType = val(p, "AreaType").toUpperCase();
                area.Position = val(p, "Position");
                area.Dimension = val(p, "Dimension");

                if (p.contains("\"Classification\"")) {
                    area.classification = val(p, "Classification");
                } else {
                    area.classification = "";
                }

                if (!area.AreaType.isEmpty()) {
                    int[] pos = area.getPos();
                    int[] dim = area.getDim();

                    // ID bepalen
                    if (p.contains("\"ID\"")) {
                        String idStr = val(p, "ID");
                        area.id = Integer.parseInt(idStr.replaceAll("[^0-9]", ""));
                    } else if (area.AreaType.matches("ROOM|CINEMA|FITNESS|RESTAURANT")) {
                        area.id = roomCounter++;
                    } else {
                        area.id = -1;
                    }

                    // Capaciteit bepalen
                    if (p.contains("\"Capacity\"")) {
                        String capStr = val(p, "Capacity");
                        area.capacity = Integer.parseInt(capStr.replaceAll("[^0-9]", ""));
                    } else {
                        if (area.AreaType.equals("CINEMA")) {
                            area.capacity = 10;
                        } else if (area.AreaType.equals("RESTAURANT")) {
                            area.capacity = 5;
                        } else {
                            area.capacity = 1;
                        }
                    }

                    // Originele JSON-positie behouden.
                    area.Position = pos[0] + ", " + pos[1];
                    areas.add(area);

                    // Maximale grenzen bepalen.
                    maxGridX = Math.max(maxGridX, pos[0] + dim[0]);
                    maxGridY = Math.max(maxGridY, pos[1] + dim[1]);
                }
            }

            // =========================
            // VASTE ONDERDELEN
            // =========================

            // Liftschacht: start op rij 1, net als de kamers.
            int liftX = 0;
            int liftY = 1;
            int liftWidth = 1;
            int liftHeight = maxGridY - 1;

            // Trap: 1 blok rechts van de kamers en 1 blok omlaag.
            int trapX = maxGridX + 1;
            int trapY = 1;
            int trapWidth = 1;
            int trapHeight = maxGridY - 1;

            // Backrooms: rechts naast de trap, ook 1 blok omlaag.
            int backroomsX = trapX + 1;
            int backroomsY = 1;
            int backroomsWidth = 1;
            int backroomsHeight = maxGridY - 1;

            // Receptie: onderaan in dezelfde kolom als backrooms.
            int receptionX = backroomsX;
            int receptionY = maxGridY;
            int receptionWidth = 1;
            int receptionHeight = 1;

            // Lobby loopt tot aan de receptiekolom.
            int lobbyX = 0;
            int lobbyY = maxGridY;
            int lobbyWidth = receptionX;
            int lobbyHeight = 1;

            areas.add(createArea(
                    "LIFTSCHACHT",
                    "",
                    liftX + ", " + liftY,
                    liftWidth + ", " + liftHeight,
                    -99,
                    10
            ));

            areas.add(createArea(
                    "TRAP",
                    "",
                    trapX + ", " + trapY,
                    trapWidth + ", " + trapHeight,
                    -98,
                    100
            ));

            areas.add(createArea(
                    "BACKROOMS",
                    "",
                    backroomsX + ", " + backroomsY,
                    backroomsWidth + ", " + backroomsHeight,
                    -102,
                    100
            ));

            areas.add(createArea(
                    "LOBBY",
                    "",
                    lobbyX + ", " + lobbyY,
                    lobbyWidth + ", " + lobbyHeight,
                    -100,
                    100
            ));

            areas.add(createArea(
                    "RECEPTION",
                    "",
                    receptionX + ", " + receptionY,
                    receptionWidth + ", " + receptionHeight,
                    -101,
                    100
            ));

        } catch (Exception e) {
            System.err.println("Fout bij genereren layout: " + e.getMessage());
            e.printStackTrace();
        }

        return areas;
    }

    private Area createArea(String type, String classification, String pos, String dim, int id, int cap) {
        Area area = new Area();
        area.AreaType = type;
        area.classification = classification;
        area.Position = pos;
        area.Dimension = dim;
        area.id = id;
        area.capacity = cap;
        return area;
    }

    private String val(String block, String key) {
        try {
            int keyIdx = block.indexOf("\"" + key + "\"");

            if (keyIdx == -1) {
                return "";
            }

            int colonIdx = block.indexOf(":", keyIdx);
            int quoteAfterColon = block.indexOf("\"", colonIdx);
            int commaAfterColon = block.indexOf(",", colonIdx);

            int start;

            if (quoteAfterColon != -1 && (commaAfterColon == -1 || quoteAfterColon < commaAfterColon)) {
                start = quoteAfterColon + 1;
            } else {
                start = colonIdx + 1;
            }

            int quoteEnd = block.indexOf("\"", start);
            int commaEnd = block.indexOf(",", start);
            int braceEnd = block.indexOf("}", start);

            int end;

            if (quoteEnd != -1) {
                end = quoteEnd;
            } else if (commaEnd != -1) {
                end = commaEnd;
            } else if (braceEnd != -1) {
                end = braceEnd;
            } else {
                end = block.length();
            }

            return block.substring(start, end).trim().replace("\"", "");
        } catch (Exception e) {
            return "";
        }
    }
}