import runtime.config.ApplicationContext;

import java.net.URI;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.grizzly.http.server.StaticHttpHandler;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

public class Main {

    private static final String DEFAULT_PORT = "8080";

    public static void main(String[] args) {

        URI baseUri = URI.create("http://0.0.0.0:" + port() + "/");
        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(baseUri, ApplicationContext.createResourceConfig());
        // shortcut: le dossier web/ est lu depuis le dossier du projet, pas depuis un jar
        server.getServerConfiguration().addHttpHandler(new StaticHttpHandler("web"), "/app");
        System.out.printf("Hero started at http://localhost:%s/app/%n", port());

    }

    private static String port() {
        String port = System.getenv("PORT");
        return port == null || port.isBlank() ? DEFAULT_PORT : port;
    }
}