package dev.batuhanynr.pulseview;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import nu.pattern.OpenCV;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;

final class PulseViewVision {

    private PulseViewVision() {}

    static Mat readImage(File file, String errorMessage) {
        OpenCV.loadLocally();
        Mat image = Imgcodecs.imread(file.getAbsolutePath());
        if (image.empty()) {
            throw new IllegalStateException(errorMessage);
        }
        return image;
    }

    static List<Point> findAdjacentAnalogRisingEdges(
        Mat windowImage,
        Rect viewport,
        Rectangle windowRect
    ) {
        Mat image = new Mat(windowImage, viewport);
        saveDebugImage("wavelength-viewport.png", image);

        Mat grayImage = new Mat();
        Imgproc.cvtColor(image, grayImage, Imgproc.COLOR_BGR2GRAY);
        Mat mask = new Mat();
        Core.inRange(grayImage, new Scalar(120), new Scalar(255), mask);
        saveDebugImage("wavelength-mask.png", mask);

        int minX = 10;
        int maxX = image.width() - 10;
        int minY = 10;
        int maxY = image.height() - 10;
        int lookaround = 28;

        List<Integer> candidates = new ArrayList<>();
        for (int x = minX + lookaround; x < maxX - lookaround; x++) {
            int leftY = averageMaskedY(mask, x - lookaround, x - 8, minY, maxY);
            int rightY = averageMaskedY(
                mask,
                x + 8,
                x + lookaround,
                minY,
                maxY
            );
            if (leftY >= 0 && rightY >= 0 && rightY < leftY - 18) {
                candidates.add(x);
            }
        }

        List<Point> edges = new ArrayList<>();
        for (int x : centerConsecutiveColumns(candidates)) {
            int leftY = averageMaskedY(mask, x - lookaround, x - 8, minY, maxY);
            int rightY = averageMaskedY(
                mask,
                x + 8,
                x + lookaround,
                minY,
                maxY
            );
            if (leftY >= 0 && rightY >= 0) {
                edges.add(new Point(x, (leftY + rightY) / 2));
            }
        }

        if (edges.size() < 2) {
            throw new NoSuchElementException(
                "Could not find two adjacent analog rising edges. candidates=" +
                    edges.size()
            );
        }

        double scaleX = windowImage.width() / (double) windowRect.getWidth();
        double scaleY = windowImage.height() / (double) windowRect.getHeight();
        Mat debug = image.clone();
        List<Point> cursors = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            Point edge = edges.get(i);
            cursors.add(
                new Point(
                    Math.max(
                        1,
                        (int) Math.round((viewport.x + edge.getX()) / scaleX)
                    ),
                    Math.max(
                        1,
                        (int) Math.round((viewport.y + edge.getY()) / scaleY)
                    )
                )
            );
            Imgproc.line(
                debug,
                new org.opencv.core.Point(edge.getX(), minY),
                new org.opencv.core.Point(edge.getX(), maxY),
                new Scalar(0, 0, 255),
                2
            );
            Imgproc.circle(
                debug,
                new org.opencv.core.Point(edge.getX(), edge.getY()),
                5,
                new Scalar(0, 0, 255),
                2
            );
        }
        saveDebugImage("wavelength-rising-edges.png", debug);
        return cursors;
    }

    static Point findTraceLabelByColor(
        Mat image,
        Rectangle windowRect,
        String hexColor
    ) {
        Scalar hsv = hsvFromHex(hexColor);
        Mat hsvImage = new Mat();
        Imgproc.cvtColor(image, hsvImage, Imgproc.COLOR_BGR2HSV);
        Mat mask = new Mat();
        Core.inRange(
            hsvImage,
            new Scalar(
                Math.max(0, hsv.val[0] - 14),
                Math.max(0, hsv.val[1] - 90),
                Math.max(0, hsv.val[2] - 90)
            ),
            new Scalar(Math.min(179, hsv.val[0] + 14), 255, 255),
            mask
        );
        saveDebugImage("decoder-mask.png", mask);

        List<MatOfPoint> contours = new ArrayList<>();
        Imgproc.findContours(
            mask,
            contours,
            new Mat(),
            Imgproc.RETR_EXTERNAL,
            Imgproc.CHAIN_APPROX_SIMPLE
        );

        Rect target = contours
            .stream()
            .map(Imgproc::boundingRect)
            .filter(rect -> rect.area() >= 100)
            .filter(rect -> rect.width >= 15 && rect.width <= 140)
            .filter(rect -> rect.height >= 12 && rect.height <= 60)
            .filter(rect -> rect.x < image.width() * 0.15)
            .filter(rect -> rect.y > 80)
            .max(Comparator.comparingInt(rect -> rect.y))
            .orElseThrow(() ->
                new NoSuchElementException(
                    "No trace label found for color " + hexColor
                )
            );

        double scaleX = image.width() / (double) windowRect.getWidth();
        double scaleY = image.height() / (double) windowRect.getHeight();
        return new Point(
            Math.max(
                1,
                (int) Math.round((target.x + target.width / 2) / scaleX)
            ),
            Math.max(
                1,
                (int) Math.round((target.y + target.height / 2) / scaleY)
            )
        );
    }

    static void saveDebugImage(String fileName, Mat image) {
        Path output = Path.of("target", "vision", fileName);
        try {
            Files.createDirectories(output.getParent());
        } catch (IOException e) {
            throw new IllegalStateException(
                "Could not create vision debug directory.",
                e
            );
        }
        Imgcodecs.imwrite(output.toString(), image);
    }

    private static List<Integer> centerConsecutiveColumns(List<Integer> columns) {
        List<Integer> centers = new ArrayList<>();
        if (columns.isEmpty()) {
            return centers;
        }

        int start = columns.get(0);
        int previous = start;
        for (int i = 1; i < columns.size(); i++) {
            int current = columns.get(i);
            if (current == previous + 1) {
                previous = current;
                continue;
            }
            centers.add((start + previous) / 2);
            start = current;
            previous = current;
        }
        centers.add((start + previous) / 2);
        return centers;
    }

    private static int averageMaskedY(
        Mat mask,
        int startX,
        int endX,
        int minY,
        int maxY
    ) {
        int sum = 0;
        int count = 0;
        int safeStartX = Math.max(0, startX);
        int safeEndX = Math.min(mask.width() - 1, endX);
        for (int x = safeStartX; x <= safeEndX; x++) {
            for (int y = minY; y < maxY; y++) {
                if (mask.get(y, x)[0] > 0) {
                    sum += y;
                    count++;
                }
            }
        }
        if (count == 0) {
            return -1;
        }
        return sum / count;
    }

    private static Scalar hsvFromHex(String hexColor) {
        String hex = hexColor.startsWith("#")
            ? hexColor.substring(1)
            : hexColor;
        if (hex.length() != 6) {
            throw new IllegalArgumentException("Expected #RRGGBB: " + hexColor);
        }

        int rgb = Integer.parseInt(hex, 16);
        int red = (rgb >> 16) & 0xff;
        int green = (rgb >> 8) & 0xff;
        int blue = rgb & 0xff;

        // OpenCV Java stores color pixels as BGR, so the RGB hex is reordered before HSV thresholding.
        Mat bgrPixel = new Mat(1, 1, CvType.CV_8UC3);
        bgrPixel.put(0, 0, blue, green, red);

        Mat hsvPixel = new Mat();
        Imgproc.cvtColor(bgrPixel, hsvPixel, Imgproc.COLOR_BGR2HSV);
        double[] hsv = hsvPixel.get(0, 0);
        return new Scalar(hsv[0], hsv[1], hsv[2]);
    }
}
