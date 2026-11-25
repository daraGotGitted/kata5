import io.javalin.Javalin;

public class Main {
    public static void main() {
        Javalin.create(config -> {
            config.routes.get("/", ctx -> ctx.result("Hola desde nginx"));
        }).start(8080);
    }
}
