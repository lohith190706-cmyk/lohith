import org.opencv.core.*;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.videoio.VideoCapture;
import org.opencv.highgui.HighGui;
import javax.swing.*;
import java.awt.*;

public class Main {
    static {
        // Loads the OpenCV library
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
    }

    public static void main(String[] args) {
        // 1. Load the face rules from your src folder
        CascadeClassifier faceDetector = new CascadeClassifier("haarcascade_frontalface_alt.xml");

        // 2. Open the Webcam
        VideoCapture camera = new VideoCapture(0);
        Mat frame = new Mat();

        if (!camera.isOpened()) {
            System.out.println("Error: Cannot open camera.");
            return;
        }

        System.out.println("Camera Active. Scanning for faces...");

        // 3. The Continuous Scanning Loop
        while (true) {
            if (camera.read(frame)) {
                MatOfRect faceDetections = new MatOfRect();
                faceDetector.detectMultiScale(frame, faceDetections);

                if (faceDetections.toArray().length > 0) {
                    System.out.println("Face Detected! Welcome to Campus.");

                    //STEP 2:
                    showmap();

                    speak("Welcome to campus.Here is the map to guide you:");

                    // STEP 3: SAVE THE PHOTO
                    Imgcodecs.imwrite("src/visitor_log.jpg", frame);
                    System.out.println("Snapshot saved successfully!");
// This converts the 'frame' into a window you can actually see
                    HighGui.imshow("Campus Receptionist View", frame);
                    HighGui.waitKey(1);
                    // SPEECH COMMAND
                    speak("Hello visitor, welcome to the campus.");

                    // Delay so it doesn't repeat too fast
                    try { Thread.sleep(5000); } catch (Exception e) {}
                }
            }
        }
    }

    // This method MUST be outside the main method but inside the Main class
    public static void speak(String message) {
        try {
            Runtime.getRuntime().exec("mshta vbscript:Execute(\"CreateObject(\"\"SAPI.SpVoice\"\").Speak(\"\"" + message + "\"\")(window.close)\")");
        } catch (Exception e) {
            System.out.println("Voice Error: " + e.getMessage());
        }
    }
    public static void showMap() {
        // This creates a simple window to display an image
        JFrame frame = new JFrame("Campus Navigator");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Replace "map.jpg" with the name of your campus map image file
        ImageIcon mapIcon = new ImageIcon("src/campus_map.jpg");
        JLabel label = new JLabel(mapIcon);

        frame.add(label);
        frame.pack();
        frame.setVisible(true);

        // Auto-close the map after 10 seconds
        new Thread(() -> {
            try { Thread.sleep(10000); frame.dispose(); } catch (Exception e) {}
        }).start();
    }
}