import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

class Point {
    int x, y;

    Point(int x, int y) {
        this.x = x;
        this.y = y;
    }
}

class SutherlandHodgman {

    // Check if point is inside clipping edge
    private boolean isInside(Point p, Point a, Point b) {
        return (b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x) >= 0;
    }

    // Find intersection point
    private Point intersection(Point p1, Point p2, Point a, Point b) {
        float A1 = p2.y - p1.y;
        float B1 = p1.x - p2.x;
        float C1 = A1 * p1.x + B1 * p1.y;

        float A2 = b.y - a.y;
        float B2 = a.x - b.x;
        float C2 = A2 * a.x + B2 * a.y;

        float det = A1 * B2 - A2 * B1;

        int x = (int) ((B2 * C1 - B1 * C2) / det);
        int y = (int) ((A1 * C2 - A2 * C1) / det);

        return new Point(x, y);
    }

    // Clipping function
    public ArrayList<Point> clipPolygon(ArrayList<Point> subject, ArrayList<Point> clipper) {
        ArrayList<Point> output = subject;

        for (int i = 0; i < clipper.size(); i++) {
            Point A = clipper.get(i);
            Point B = clipper.get((i + 1) % clipper.size());

            ArrayList<Point> input = new ArrayList<>(output);
            output.clear();

            for (int j = 0; j < input.size(); j++) {
                Point P = input.get(j);
                Point Q = input.get((j + 1) % input.size());

                boolean P_inside = isInside(P, A, B);
                boolean Q_inside = isInside(Q, A, B);

                if (P_inside && Q_inside) {
                    output.add(Q);
                } else if (P_inside && !Q_inside) {
                    output.add(intersection(P, Q, A, B));
                } else if (!P_inside && Q_inside) {
                    output.add(intersection(P, Q, A, B));
                    output.add(Q);
                }
            }
        }
        return output;
    }
}

class ClipDemo extends JPanel {

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Subject polygon
        ArrayList<Point> subject = new ArrayList<>();
        subject.add(new Point(100, 150));
        subject.add(new Point(200, 50));
        subject.add(new Point(300, 150));
        subject.add(new Point(250, 300));
        subject.add(new Point(150, 300));

        // Clipping window (rectangle)
        ArrayList<Point> clipper = new ArrayList<>();
        clipper.add(new Point(150, 100));
        clipper.add(new Point(350, 100));
        clipper.add(new Point(350, 250));
        clipper.add(new Point(150, 250));

        // Draw original polygon
        g.setColor(Color.RED);
        drawPolygon(g, subject);

        // Draw clipping window
        g.setColor(Color.BLUE);
        drawPolygon(g, clipper);

        // Perform clipping
        SutherlandHodgman algo = new SutherlandHodgman();
        ArrayList<Point> result = algo.clipPolygon(subject, clipper);

        // Draw clipped polygon
        g.setColor(Color.GREEN);
        drawPolygon(g, result);
    }

    private void drawPolygon(Graphics g, ArrayList<Point> poly) {
        for (int i = 0; i < poly.size(); i++) {
            Point p1 = poly.get(i);
            Point p2 = poly.get((i + 1) % poly.size());
            g.drawLine(p1.x, p1.y, p2.x, p2.y);
        }
    }
}

public class PolygonClippingDemo {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Sutherland-Hodgman Polygon Clipping");
        ClipDemo panel = new ClipDemo();

        frame.add(panel);
        frame.setSize(500, 450);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}
