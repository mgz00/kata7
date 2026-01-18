package software.ulpgc.kata6.app.delta;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;
import software.ulpgc.kata6.app.DatabaseRecorder;
import software.ulpgc.kata6.app.DatabaseStore;
import software.ulpgc.kata6.app.Deserializer;
import software.ulpgc.kata6.app.RemoteStore;
import software.ulpgc.kata6.architecture.model.Movie;
import software.ulpgc.kata6.architecture.tasks.HistogramBuilder;
import software.ulpgc.kata6.architecture.viewmodel.Histogram;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;


public class Main {
    private static final File database = new File("movies.db");
    public record Bin(int bin, int count) {}
    public record HistogramResponse(String title, String x, String y, String legend, List<Bin> bins){}

    public static void main(String[] args) throws SQLException {
        Connection connection = openConnection();
        importMoviesFromRemoteIfRequired(connection);
        var store = new DatabaseStore(connection);
        Javalin app = Javalin.create();

        app.get("/histogram", ctx -> histogram(ctx, store));
        app.get ("/movies", ctx ->ctx.json(store.movies().limit(50).toList()));

        app.start(8080);
    }

    private static void histogram( Context ctx, DatabaseStore store) {
        int from = queryInt(ctx, "from", 1930);
        int to = queryInt(ctx, "to", 2010);

        String title = ctx.queryParam("title") != null ? ctx.queryParam("title"): "mocies per Year";
        String x = ctx.queryParam("x") != null ? ctx.queryParam("x"): "Year";
        String y = ctx.queryParam("y") != null ? ctx.queryParam("y"): "count";
        String legend = ctx.queryParam("legend") != null ? ctx.queryParam("legend"): "movies";

        Stream<Movie> movies = store.movies()
                .filter(m-> m.year() >= from)
                .filter(m-> m.year() >= to);

        Histogram histogram = HistogramBuilder.with(movies)
                .title(title)
                .x(x)
                .y(y)
                .legend(legend)
                .build(Movie::year);

        List<Bin> bins = StreamSupport.stream(histogram.spliterator(), false)
                .sorted(Comparator.naturalOrder())
                .map(bin -> new Bin(bin, histogram.count(bin)))
                .toList();

        ctx.status(200);
        ctx.json(new HistogramResponse(title, x, y, legend, bins));

    }

    private static int queryInt(Context ctx, String name, int def) {
        String v = ctx.queryParam(name);
        if(v== null) return def;
        try{return Integer.parseInt(v);}catch(Exception e){return def;}
    }


    private static void importMoviesFromRemoteIfRequired(Connection connection) throws SQLException {
        if(database.length()>0)return;
        new DatabaseRecorder(connection).put(new RemoteStore(Deserializer::fromTsv).movies());


    }
    public static Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.getAbsolutePath());
        connection.setAutoCommit(false);
        return connection;
    }
}

