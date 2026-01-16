import org.opencv.core.*;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;
import org.opencv.imgproc.Imgproc;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.image.BufferedImage;
import java.sql.*;

public class Main extends JFrame {
    private JLabel cameraView;
    private DefaultTableModel model;
    private static CascadeClassifier detector;
    private long lastLogTime = 0;

    public Main() {
        setTitle("MIT Mysore - Smart Receptionist (Full Info)");
        setLayout(new BorderLayout());
        cameraView = new JLabel();
        add(cameraView, BorderLayout.CENTER);
        model = new DefaultTableModel(new String[]{"Name", "Phone", "Place", "Reason"}, 0);
        add(new JScrollPane(new JTable(model)), BorderLayout.SOUTH);
        setSize(900, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        detector = new CascadeClassifier("haarcascade_frontalface_alt.xml");
        new Main().startSystem();
    }

    public void startSystem() {
        VideoCapture capture = new VideoCapture(0);
        Mat frame = new Mat();
        MatOfRect faces = new MatOfRect();
        while (capture.read(frame)) {
            detector.detectMultiScale(frame, faces);
            for (Rect rect : faces.toArray()) {
                Imgproc.rectangle(frame, new org.opencv.core.Point(rect.x, rect.y),
                        new org.opencv.core.Point(rect.x + rect.width, rect.y + rect.height),
                        new Scalar(0, 255, 0), 2);

                if (System.currentTimeMillis() - lastLogTime > 20000) {
                    saveToDB(); // Trigger input form
                    lastLogTime = System.currentTimeMillis();
                }
            }
            cameraView.setIcon(new ImageIcon(matToImg(frame)));
            cameraView.repaint();
        }
    }

    private void saveToDB() {
        // Collect All Visitor Details
        String vName = JOptionPane.showInputDialog(this, "Enter Visitor Name:");
        String vPhone = JOptionPane.showInputDialog(this, "Enter Phone Number:");
        String vPlace = JOptionPane.showInputDialog(this, "Where are they from?");
        String vReason = JOptionPane.showInputDialog(this, "Reason for Visit:");

        if(vName == null || vPhone == null) return;

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/campus_db", "root", "")) {
            String sql = "INSERT INTO visitor_logs (name, phone, place, reason, arrival_time, visit_count) " +
                    "VALUES (?, ?, ?, ?, NOW(), 1) " +
                    "ON DUPLICATE KEY UPDATE visit_count = visit_count + 1, arrival_time = NOW(), exit_time = NULL";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, vName);
            ps.setString(2, vPhone);
            ps.setString(3, vPlace);
            ps.setString(4, vReason);
            ps.executeUpdate();
            refreshTable(con);
        } catch (SQLException e) { System.out.println("DB Error: " + e.getMessage()); }
    }

    private void refreshTable(Connection con) throws SQLException {
        ResultSet rs = con.createStatement().executeQuery("SELECT * FROM visitor_logs ORDER BY arrival_time DESC");
        model.setRowCount(0);
        while(rs.next()) {
            model.addRow(new Object[]{rs.getString("name"), rs.getString("phone"), rs.getString("place"), rs.getString("reason")});
        }
    }

    private BufferedImage matToImg(Mat m) {
        int type = (m.channels() > 1) ? BufferedImage.TYPE_3BYTE_BGR : BufferedImage.TYPE_BYTE_GRAY;
        BufferedImage img = new BufferedImage(m.cols(), m.rows(), type);
        m.get(0, 0, ((java.awt.image.DataBufferByte) img.getRaster().getDataBuffer()).getData());
        return img;
    }
}