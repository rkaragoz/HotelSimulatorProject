package controller;

import model.Area;
import model.Service;
import model.SimulationData;
import view.ServiceDialog;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StartScreenController {
    private final ServiceManager sm;
    private final DefaultListModel<String> model;

    public StartScreenController(ServiceManager sm, DefaultListModel<String> model) {
        this.sm = sm;
        this.model = model;
    }

    public void handleAdd(JFrame parent) {
        Service s = ServiceDialog.show(parent);
        if (s != null) {
            if (sm.overlapt(s.gridX, s.gridY, s.width, s.height)) {
                JOptionPane.showMessageDialog(parent, "Overlap gedetecteerd!");
            } else {
                sm.addService(s);
                model.addElement(s.type + " | " + s.gridX + "," + s.gridY);
            }
        }
    }

    public void handleStart(JFrame parent, int capacity) {
        // --- NIEUW: Vraag om aantal gasten ---
        String input = JOptionPane.showInputDialog(parent, "Hoeveel gasten mogen er maximaal komen?", "Simulatie Starten", JOptionPane.QUESTION_MESSAGE);
        int chosenCapacity = capacity;
        try {
            if (input != null && !input.isEmpty()) {
                chosenCapacity = Integer.parseInt(input);
            }
        } catch (NumberFormatException e) {
            System.out.println("Ongeldige invoer, we gebruiken standaard capaciteit.");
        }

        parent.dispose();

        layoutGenerator gen = new layoutGenerator();
        List<Area> areas = gen.generateLayout("src/layout.json");

        if (areas.isEmpty()) {
            System.err.println("WAARSCHUWING: Geen areas geladen!");
        }

        SimulationPanel panel = new SimulationPanel(areas, sm.getServices(), chosenCapacity);

        JFrame frame = new JFrame("Hotel Simulator");
        frame.setLayout(new BorderLayout());
        frame.add(new JScrollPane(panel), BorderLayout.CENTER);
        frame.add(panel.createBottomPanel(), BorderLayout.SOUTH);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}