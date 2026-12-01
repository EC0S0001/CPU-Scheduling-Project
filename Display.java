import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;

public class Display extends JFrame {

    private Color bg = new Color(24, 18, 39);
    private Color panel = new Color(43, 34, 62);
    private Color purple = new Color(137, 91, 190);
    private Color hoverPurple = new Color(165, 120, 215);
    private Color lavender = new Color(211, 185, 239);
    private Color white = new Color(248, 244, 252);

    private JTextField pidField, arrivalField, burstField;
    private JTextField priorityField, quantumField;

    private JComboBox<String> algorithmBox;

    private DefaultTableModel processModel, resultModel;
    private JTable processTable, resultTable;

    private JLabel avgTAT, avgWT, avgRT;
    private GanttChartPanel ganttChart;

    public Display() {
        setTitle("CPU Scheduling Simulator");
        setSize(1150, 780);
        setMinimumSize(new Dimension(1000, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(bg);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createBottomButtons(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setBackground(bg);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 12, 22));

        JLabel title = new JLabel("CPU Scheduling Simulator");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(white);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Pick an algorithm, add your processes, and see the results and Gantt chart.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(lavender);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);
        return header;
    }

    // TWO-COLUMN MAIN CONTENT
    private JScrollPane createMainContent() {
        JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
        content.setBackground(bg);
        content.setBorder(BorderFactory.createEmptyBorder(8, 22, 12, 22));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(createSetupPanel());
        left.add(Box.createVerticalStrut(14));
        left.add(createProcessPanel());

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.add(createResultsPanel());
        right.add(Box.createVerticalStrut(14));
        right.add(createGanttPanel());

        content.add(left);
        content.add(right);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(bg);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    // COMBINED SETUP PANEL
    private JPanel createSetupPanel() {
        JPanel p = makePanel();
        p.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 8);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = makeSectionTitle("SETUP");
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4;
        p.add(heading, c);

        algorithmBox = new JComboBox<>(new String[]{"Round Robin", "FCFS", "SJF / SJN", "Priority"});
        algorithmBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        algorithmBox.setBackground(new Color(34, 27, 49));
        algorithmBox.setForeground(white);
        quantumField = new JTextField("2");
        styleField(quantumField);

        c.gridwidth = 1; c.gridy = 1;
        c.gridx = 0; p.add(makeLabel("ALGORITHM"), c);
        c.gridx = 1; c.weightx = 1; p.add(algorithmBox, c);
        c.gridx = 2; c.weightx = 0; p.add(makeLabel("TIME QUANTUM"), c);
        c.gridx = 3; c.weightx = 0.7; p.add(quantumField, c);

        pidField = new JTextField(); arrivalField = new JTextField();
        burstField = new JTextField(); priorityField = new JTextField();
        styleField(pidField); styleField(arrivalField); styleField(burstField); styleField(priorityField);

        c.gridy = 2; c.weightx = 0;
        c.gridx = 0; p.add(makeLabel("PROCESS ID"), c);
        c.gridx = 1; p.add(makeLabel("ARRIVAL"), c);
        c.gridx = 2; p.add(makeLabel("BURST"), c);
        c.gridx = 3; p.add(makeLabel("PRIORITY"), c);

        c.gridy = 3;
        c.gridx = 0; p.add(pidField, c);
        c.gridx = 1; p.add(arrivalField, c);
        c.gridx = 2; p.add(burstField, c);
        c.gridx = 3; p.add(priorityField, c);

        RoundedButton addButton = new RoundedButton("Add Process");
        addButton.addActionListener(e -> addProcess());
        RoundedButton removeButton = new RoundedButton("Remove Selected");
        removeButton.addActionListener(e -> removeProcess());
        c.gridy = 4; c.gridx = 0; c.gridwidth = 2; c.weightx = 1;
        p.add(addButton, c);
        c.gridx = 2; c.gridwidth = 2;
        p.add(removeButton, c);

        algorithmBox.addActionListener(e -> quantumField.setEnabled(algorithmBox.getSelectedItem().equals("Round Robin")));
        p.setPreferredSize(new Dimension(500, 220));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        return p;
    }

    private JPanel createProcessPanel() {
        JPanel p = makePanel();
        p.setLayout(new BorderLayout(8, 8));
        p.setPreferredSize(new Dimension(500, 300));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        JLabel title = makeSectionTitle("PROCESS LIST");
        p.add(title, BorderLayout.NORTH);

        processModel = new DefaultTableModel(
            new String[]{
                "Process ID",
                "Arrival Time",
                "Burst Time",
                "Priority"
            }, 0
        );

        processTable = makeTable(processModel);

        JScrollPane tableScroll = new JScrollPane(processTable);
        tableScroll.setPreferredSize(new Dimension(460, 220));
        tableScroll.getViewport().setBackground(new Color(34, 27, 49));

        p.add(tableScroll, BorderLayout.CENTER);

        return p;
    }

    private JPanel createResultsPanel() {
        JPanel p = makePanel();
        p.setLayout(new BorderLayout(8, 8));
        p.setPreferredSize(new Dimension(500, 340));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));

        p.add(makeSectionTitle("SIMULATION RESULTS"), BorderLayout.NORTH);

        resultModel = new DefaultTableModel(
            new String[]{
                "Process ID",
                "Completion Time",
                "Turnaround Time",
                "Waiting Time",
                "Response Time"
            }, 0
        );

        resultTable = makeTable(resultModel);

        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.setPreferredSize(new Dimension(460, 205));
        tableScroll.getViewport().setBackground(new Color(34, 27, 49));

        p.add(tableScroll, BorderLayout.CENTER);

        JPanel summary = new JPanel(new GridLayout(1, 3, 10, 0));
        summary.setBackground(panel);

        avgTAT = makeSummaryLabel("Average TAT: 0.00");
        avgWT = makeSummaryLabel("Average WT: 0.00");
        avgRT = makeSummaryLabel("Average RT: 0.00");

        summary.add(avgTAT);
        summary.add(avgWT);
        summary.add(avgRT);

        p.add(summary, BorderLayout.SOUTH);

        return p;
    }

    private JPanel createGanttPanel() {
        JPanel p = makePanel();
        p.setLayout(new BorderLayout(5, 8));
        p.setPreferredSize(new Dimension(500, 210));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        p.add(makeSectionTitle("GANTT CHART"), BorderLayout.NORTH);

        ganttChart = new GanttChartPanel();

        JScrollPane chartScroll = new JScrollPane(
            ganttChart,
            JScrollPane.VERTICAL_SCROLLBAR_NEVER,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        chartScroll.setBorder(BorderFactory.createEmptyBorder());
        chartScroll.getViewport().setBackground(new Color(27, 20, 40));
        chartScroll.getHorizontalScrollBar().setUnitIncrement(25);

        p.add(chartScroll, BorderLayout.CENTER);

        return p;
    }

    private JPanel createBottomButtons() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 12));
        bottom.setBackground(bg);
        bottom.setBorder(BorderFactory.createMatteBorder(
            1, 0, 0, 0, new Color(75, 59, 101)
        ));

        RoundedButton runButton = new RoundedButton("Run Simulation");
        runButton.setPreferredSize(new Dimension(190, 45));
        runButton.addActionListener(e -> runSimulation());

        RoundedButton clearButton = new RoundedButton("Clear All");
        clearButton.setPreferredSize(new Dimension(140, 45));
        clearButton.addActionListener(e -> clearAll());

        bottom.add(runButton);
        bottom.add(clearButton);

        return bottom;
    }

    private JPanel makePanel() {
        JPanel p = new JPanel();

        p.setBackground(panel);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(75, 59, 101)
            ),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        return p;
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(lavender);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        return label;
    }

    private JLabel makeSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(lavender);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }

    private JLabel makeSummaryLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);

        label.setOpaque(true);
        label.setBackground(new Color(54, 43, 77));
        label.setForeground(white);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        return label;
    }

    private void styleField(JTextField field) {
        field.setBackground(new Color(24, 18, 39));
        field.setForeground(white);
        field.setCaretColor(white);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(91, 69, 125)),
            BorderFactory.createEmptyBorder(5, 7, 5, 7)
        ));

        field.setPreferredSize(new Dimension(68, 34));
    }

    private JTable makeTable(DefaultTableModel model) {
        JTable table = new JTable(model);

        table.setBackground(new Color(34, 27, 49));
        table.setShowVerticalLines(false);
        table.setForeground(white);
        table.setGridColor(new Color(75, 62, 94));
        table.setSelectionBackground(purple);
        table.setSelectionForeground(white);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(purple);
        header.setForeground(white);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(100, 32));

        return table;
    }

    private void addProcess() {
        try {
            String id = pidField.getText().trim();

            int arrival = Integer.parseInt(arrivalField.getText().trim());
            int burst = Integer.parseInt(burstField.getText().trim());

            int priority = priorityField.getText().trim().isEmpty()
                ? 0
                : Integer.parseInt(priorityField.getText().trim());

            if (id.isEmpty() || arrival < 0 || burst <= 0 || priority < 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid process information."
                );
                return;
            }

            // Check duplicate Process ID
            for (int i = 0; i < processModel.getRowCount(); i++) {
                String existingID =
                    processModel.getValueAt(i, 0).toString();

                if (existingID.equalsIgnoreCase(id)) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Process ID already exists."
                    );
                    return;
                }
            }

            processModel.addRow(new Object[]{
                id, arrival, burst, priority
            });

            processTable.revalidate();
            processTable.repaint();

            pidField.setText("");
            arrivalField.setText("");
            burstField.setText("");
            priorityField.setText("");

            pidField.requestFocus();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter valid whole numbers."
            );
        }
    }

    private void removeProcess() {
        int selected = processTable.getSelectedRow();

        if (selected >= 0) {
            processModel.removeRow(
                processTable.convertRowIndexToModel(selected)
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Please select a process first."
            );
        }
    }

    private void runSimulation() {
        if (processModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Please add at least one process."
            );
            return;
        }

        String selected = algorithmBox.getSelectedItem().toString();

        if (!selected.equals("Round Robin")) {
            JOptionPane.showMessageDialog(
                this,
                "null."
            );
            return;
        }

        try {
            int quantum = Integer.parseInt(
                quantumField.getText().trim()
            );

            if (quantum <= 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Time Quantum must be greater than zero."
                );
                return;
            }

            ArrayList<Process> list = new ArrayList<>();

            for (int i = 0; i < processModel.getRowCount(); i++) {
                list.add(new Process(
                    processModel.getValueAt(i, 0).toString(),
                    Integer.parseInt(
                        processModel.getValueAt(i, 1).toString()
                    ),
                    Integer.parseInt(
                        processModel.getValueAt(i, 2).toString()
                    ),
                    Integer.parseInt(
                        processModel.getValueAt(i, 3).toString()
                    )
                ));
            }

            RoundRobin scheduler = new RoundRobin();
            scheduler.run(list, quantum);
            ganttChart.setSegments(scheduler.getSegments());

            resultModel.setRowCount(0);

            double totalTAT = 0;
            double totalWT = 0;
            double totalRT = 0;

            for (Process p : list) {
                resultModel.addRow(new Object[]{
                    p.id,
                    p.completion,
                    p.turnaround,
                    p.waiting,
                    p.response
                });

                totalTAT += p.turnaround;
                totalWT += p.waiting;
                totalRT += p.response;
            }

            int count = list.size();

            avgTAT.setText(String.format(
                "Average TAT: %.2f", totalTAT / count
            ));

            avgWT.setText(String.format(
                "Average WT: %.2f", totalWT / count
            ));

            avgRT.setText(String.format(
                "Average RT: %.2f", totalRT / count
            ));

            resultTable.revalidate();
            resultTable.repaint();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "Please check your input values."
            );
        }
    }

    private void clearAll() {
        processModel.setRowCount(0);
        resultModel.setRowCount(0);
        ganttChart.setSegments(new ArrayList<RoundRobin.Segment>());

        avgTAT.setText("Average TAT: 0.00");
        avgWT.setText("Average WT: 0.00");
        avgRT.setText("Average RT: 0.00");

        pidField.setText("");
        arrivalField.setText("");
        burstField.setText("");
        priorityField.setText("");
        quantumField.setText("2");
    }

    private class GanttChartPanel extends JPanel {

        private ArrayList<RoundRobin.Segment> segments = new ArrayList<>();
        private final Color[] colors = {
            new Color(151, 103, 232),
            new Color(232, 83, 158),
            new Color(54, 202, 190),
            new Color(255, 190, 55),
            new Color(104, 145, 235),
            new Color(226, 116, 83)
        };
        private int pixelsPerUnit = 42;

        GanttChartPanel() {
            setBackground(new Color(27, 20, 40));
            setPreferredSize(new Dimension(680, 115));
        }

        void setSegments(ArrayList<RoundRobin.Segment> newSegments) {
            segments = new ArrayList<>(newSegments);

            int totalTime = 0;
            for (RoundRobin.Segment segment : segments) {
                totalTime = Math.max(totalTime, segment.end);
            }

            int chartWidth = Math.max(680, totalTime * pixelsPerUnit + 55);
            setPreferredSize(new Dimension(chartWidth, 115));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int left = 18;
            int top = 22;
            int blockHeight = 38;

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));

            if (segments.isEmpty()) {
                g2.setColor(new Color(178, 164, 195));
                g2.drawString("Run the simulation to display the Gantt chart.", 18, 55);
                g2.dispose();
                return;
            }

            for (int i = 0; i < segments.size(); i++) {
                RoundRobin.Segment segment = segments.get(i);
                int x = left + segment.start * pixelsPerUnit;
                int width = (segment.end - segment.start) * pixelsPerUnit;

                Color blockColor;
                if (segment.id.equals("Idle")) {
                    blockColor = new Color(105, 99, 119);
                } else {
                    blockColor = colors[Math.floorMod(segment.id.hashCode(), colors.length)];
                }

                g2.setColor(blockColor);
                g2.fill(new RoundRectangle2D.Float(
                    x, top, width - 3, blockHeight, 10, 10
                ));

                g2.setColor(segment.id.equals("Idle") ? white : new Color(31, 23, 43));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int textX = x + (width - 3 - fm.stringWidth(segment.id)) / 2;
                int textY = top + (blockHeight - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(segment.id, textX, textY);

                g2.setColor(new Color(190, 178, 207));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.drawString(String.valueOf(segment.start), x, top + blockHeight + 19);
            }

            RoundRobin.Segment last = segments.get(segments.size() - 1);
            int endX = left + last.end * pixelsPerUnit;
            g2.setColor(new Color(190, 178, 207));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString(String.valueOf(last.end), endX - 3, top + blockHeight + 19);

            g2.dispose();
        }
    }

    private class RoundedButton extends JButton {

        private boolean hovered = false;

        RoundedButton(String text) {
            super(text);

            setForeground(white);
            setBackground(purple);
            setFont(new Font("Segoe UI", Font.BOLD, 13));

            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);

            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(150, 38));

            setMargin(new Insets(8, 14, 8, 14));

            addMouseListener(new MouseAdapter() {

                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    setBackground(hoverPurple);
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    setBackground(purple);
                    repaint();
                }
            });
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            if (hovered) {
                g2.translate(-getWidth() * 0.02, -getHeight() * 0.02);
                g2.scale(1.04, 1.04);
            }

            g2.setColor(getBackground());

            g2.fill(new RoundRectangle2D.Float(
                0, 0,
                getWidth(), getHeight(),
                18, 18
            ));

            g2.dispose();

            super.paintComponent(g);
        }
    }
}