import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.time.Instant;
import java.util.Random;
import com.sun.net.httpserver.HttpServer;

public class LogGenerator {

    private static final Random random = new Random();

    private static void logInfo(String msg) {
        System.out.println(Instant.now() + " INFO  " + msg);
    }

    private static void logWarn(String msg) {
        System.out.println(Instant.now() + " WARN  " + msg);
    }

    private static void logError(String msg, Exception e) {
        System.err.println(Instant.now() + " ERROR " + msg);
        if (e != null) e.printStackTrace();
    }

    public static void main(String[] args) throws IOException {
        int port = 8080;

        logInfo("Starting Java Log Generator...");

        // periodic logs
        new Thread(() -> {
            while (true) {
                try {
                    logInfo("Heartbeat: service running");

                    if (random.nextDouble() < 0.3) {
                        logWarn("High CPU usage detected");
                    }

                    if (random.nextDouble() < 0.25) {
                        try {
                            simulateError();
                        } catch (Exception e) {
                            logError("Runtime exception occurred", e);
                        }
                    }

                    Thread.sleep(3000);
                } catch (InterruptedException ignored) {}
            }
        }).start();

        // simple HTTP server
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/error", exchange -> {
            logError("Manual error endpoint hit", new RuntimeException("Manual exception"));
            String response = "Error generated\n";
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });

        server.createContext("/crash", exchange -> {
            logError("Manual crash triggered", null);
            throw new RuntimeException("Crash endpoint invoked");
        });

        server.start();
        logInfo("Server started on port " + port);
    }

    private static void simulateError() {
        String str = null;
        str.length(); // NullPointerException
    }
}