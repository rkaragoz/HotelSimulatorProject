package controller;

import model.Area;
import model.Service;
import model.SimulationData;
import view.SimulationRenderer;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

public class SimulationPanel extends JPanel {
    private final SimulationData data;
    private final SimulationRenderer renderer;
    private final SimulationController controller;
    private JLabel statusLabel;

    private static final int TILE_SIZE = 60;

    // Verhoog deze waarde voor meer zoom.
    // 1.00 = normale grootte
    // 1.15 = klein beetje groter
    // 1.25 = duidelijk groter
    // 1.35 = groot
    private static final double ZOOM_FACTOR = 1.25;

    private final int layoutWidth;
    private final int layoutHeight;

    public SimulationPanel(List<Area> areas, List<Service> services, int capacity) {
        this.data = new SimulationData(areas, services, capacity);
        this.renderer = new SimulationRenderer();
        this.controller = new SimulationController(data);

        this.layoutWidth = calculateLayoutWidth(areas);
        this.layoutHeight = calculateLayoutHeight(areas);

        int panelWidth = (int) Math.ceil(layoutWidth * ZOOM_FACTOR);
        int panelHeight = (int) Math.ceil(layoutHeight * ZOOM_FACTOR);

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(panelWidth, panelHeight));
        setMinimumSize(new Dimension(panelWidth, panelHeight));
        setMaximumSize(new Dimension(panelWidth, panelHeight));

        Timer timer = new Timer(16, e -> {
            controller.updateTick();

            if (statusLabel != null) {
                statusLabel.setText(
                        "Hotel Status: Actief | Gasten: " + data.getGuestCount()
                );
            }

            repaint();
        });

        timer.start();
    }

    private int calculateLayoutWidth(List<Area> areas) {
        int maxGridX = 0;

        for (Area area : areas) {
            int[] pos = area.getPos();
            int[] dim = area.getDim();

            maxGridX = Math.max(maxGridX, pos[0] + dim[0]);
        }

        return maxGridX * TILE_SIZE;
    }

    private int calculateLayoutHeight(List<Area> areas) {
        int maxGridY = 0;

        for (Area area : areas) {
            int[] pos = area.getPos();
            int[] dim = area.getDim();

            maxGridY = Math.max(maxGridY, pos[1] + dim[1]);
        }

        return maxGridY * TILE_SIZE;
    }

    public JPanel createBottomPanel() {
        JPanel bottom = new JPanel();

        statusLabel = new JLabel("Hotel Status: Initialiseren...");
        bottom.add(statusLabel);

        return bottom;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        // Belangrijk voor pixel-art: geen blur bij inzoomen.
        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_OFF
        );

        g2.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_SPEED
        );

        // Zoom toepassen op alles wat de renderer tekent.
        g2.scale(ZOOM_FACTOR, ZOOM_FACTOR);

        renderer.render(g2, data);

        g2.dispose();
    }
}