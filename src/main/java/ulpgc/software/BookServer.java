package ulpgc.software;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import io.javalin.Javalin;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class BookServer {
    private final int port;
    private final List<Book> bookList = new ArrayList<>();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private final String nodeId;
    private final String serviceId;
    private final String serviceName;
    private final String serviceAddress;

    public BookServer(int port) {
        this.port = port;
        this.nodeId = System.getenv().getOrDefault("NODE_ID", "node-unknown");
        this.serviceId = System.getenv().getOrDefault("SERVICE_ID", this.nodeId);
        this.serviceName = System.getenv().getOrDefault("SERVICE_NAME", "catalog-v1");
        this.serviceAddress = System.getenv().getOrDefault("SERVICE_ADDRESS", "localhost");
    }

    private void addBook(String title, String author) {
        this.bookList.add(new Book(this.bookList.size(), title, author));
    }

    private Book getBook(int id) {
        return this.bookList.get(id);
    }

    private void modBook(int id, String title, String author) {
        this.bookList.set(id, new Book(id, title, author));
    }

    public void run() {
        Javalin.create(config -> {
            config.routes.get("/health", ctx -> ctx.status(200).result("OK"));

            config.routes.get("/book", ctx -> {
                String idStr = ctx.queryParam("id");

                if (idStr == null || idStr.isBlank()) {
                    ctx.status(404).result("Couldn't find book");
                    return;
                }

                ctx.status(200).result(this.gson.toJson(getBook(Integer.parseInt(idStr))));
            });

            config.routes.get("/author/{author}", ctx -> {
                String author = ctx.pathParam("author");
                List<Book> matchingBooks = new ArrayList<>();
                for (Book book : this.bookList) {
                    if (book.author().equals(author)) {
                        matchingBooks.add(book);
                    }
                }

                if (matchingBooks.isEmpty()) {
                    ctx.status(400).result("No books found for author");
                    return;
                }

                ctx.status(200).result(this.gson.toJson(matchingBooks));
            });

            config.routes.post("/book", ctx -> {
                String title = ctx.queryParam("title");
                String author = ctx.queryParam("author");
                addBook(title, author);
                ctx.status(200).result("Book added");
            });

            config.routes.put("/book", ctx -> {
                String idStr = ctx.queryParam("id");
                String title = ctx.queryParam("title");
                String author = ctx.queryParam("author");

                if (idStr == null || idStr.isBlank()) {
                    ctx.status(400).result("No id query");
                    return;
                }

                if (title == null || title.isBlank()) {
                    ctx.status(400).result("No title query");
                    return;
                }

                if (author == null || author.isBlank()) {
                    ctx.status(400).result("No author query");
                    return;
                }

                modBook(Integer.parseInt(idStr), title, author);
                ctx.status(200).result("Entry modified");
            });

            config.routes.get("/bookCount", ctx ->
                    ctx.result(String.format("%d\n", this.bookList.size()))
            );
        }).start(this.port);

        System.out.println("BookServer started on port " + this.port);
        registerInConsul();
    }

    private String resolveIPv4(String hostname) throws Exception {
        InetAddress[] addresses = InetAddress.getAllByName(hostname);

        for (InetAddress address : addresses) {
            if (address instanceof Inet4Address) {
                return address.getHostAddress();
            }
        }

        throw new IllegalStateException("Couldn't find " + hostname);
    }

    private void registerInConsul() {
        try {
            String consulHost = System.getenv().getOrDefault("CONSUL_HOST", "consul");
            String consulPort = System.getenv().getOrDefault("CONSUL_PORT", "8500");

            String resolvedAddress = resolveIPv4(this.serviceAddress);

            System.out.println(
                    "Resolved SERVICE_ADDRESS: " +
                            this.serviceAddress + " -> " + resolvedAddress
            );

            JsonObject json = new JsonObject();
            json.addProperty("ID", this.serviceId);
            json.addProperty("Name", this.serviceName);
            json.addProperty("Address", resolvedAddress);
            json.addProperty("Port", this.port);

            JsonObject check = new JsonObject();
            check.addProperty(
                    "HTTP",
                    "http://" + resolvedAddress + ":" + this.port + "/health"
            );
            check.addProperty("Interval", "10s");

            json.add("Check", check);

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(
                            "http://" + consulHost + ":" + consulPort +
                                    "/v1/agent/service/register"
                    ))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json.toString()))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println(
                    "Consul register (" + this.serviceName +
                            " / " + this.nodeId + "): HTTP " +
                            response.statusCode()
            );

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                System.err.println(
                        "Consul registration error: " + response.body()
                );
            }

        } catch (Exception e) {
            System.err.println(
                    "Error registering in Consul: " + e.getMessage()
            );
            e.printStackTrace();
        }
    }
}