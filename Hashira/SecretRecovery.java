import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class SecretRecovery {

    // Function for Lagrange interpolation at x = 0
    public static double lagrangeInterpolation(double[] xs, double[] ys, int k) {
        double secret = 0.0;

        for (int i = 0; i < k; i++) {
            double term = ys[i];
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    term *= (0 - xs[j]) / (xs[i] - xs[j]);
                }
            }
            secret += term;
        }
        return secret;
    }

    public static void main(String[] args) {
        try {
            // Read JSON file into a string
            String content = new String(Files.readAllBytes(Paths.get("input.json")));

            // Extract n and k using regex
            Pattern nkPattern = Pattern.compile("\"n\"\\s*:\\s*(\\d+).*?\"k\"\\s*:\\s*(\\d+)", Pattern.DOTALL);
            Matcher nkMatcher = nkPattern.matcher(content);
            int n = 0, k = 0;
            if (nkMatcher.find()) {
                n = Integer.parseInt(nkMatcher.group(1));
                k = Integer.parseInt(nkMatcher.group(2));
            }

            // Extract all (x, y) roots
            List<Double> xsList = new ArrayList<>();
            List<Double> ysList = new ArrayList<>();

            Pattern rootPattern = Pattern.compile("\\{\\s*\"x\"\\s*:\\s*\"?(\\d+)\"?\\s*,\\s*\"y\"\\s*:\\s*\"?(\\d+)\"?\\s*}");
            Matcher rootMatcher = rootPattern.matcher(content);

            while (rootMatcher.find()) {
                xsList.add(Double.parseDouble(rootMatcher.group(1)));
                ysList.add(Double.parseDouble(rootMatcher.group(2)));
            }

            if (xsList.size() < k) {
                System.out.println("Not enough valid points to reconstruct the secret.");
                return;
            }

            // Convert to arrays (use only first k points)
            double[] xs = new double[k];
            double[] ys = new double[k];
            for (int i = 0; i < k; i++) {
                xs[i] = xsList.get(i);
                ys[i] = ysList.get(i);
            }

            // Recover secret
            double secret = lagrangeInterpolation(xs, ys, k);
            System.out.println("Recovered Secret: " + Math.round(secret));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
