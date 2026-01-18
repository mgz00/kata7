package software.ulpgc.kata5.app.alfa;

import software.ulpgc.kata5.app.*;
import software.ulpgc.kata5.architecture.model.Movie;
import software.ulpgc.kata5.architecture.tasks.HistogramBuilder;
import software.ulpgc.kata5.architecture.viewmodel.Histogram;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.stream.Stream;

public class Main {
    private static final File database = new File("movies.db");

    public static void main(String[] args) throws SQLException {
        try(Connection connection = openConnection()){
            importMoviesFromRemoteIfRequired(connection);
            Stream<Movie> movies = new DatabaseStore(connection).movies()
                    .filter(m ->m.year()>1920)
                    .filter(m ->m.year()<2010);
            Histogram histogram = HistogramBuilder.with(movies)
                    .title("Movies per Year")
                    .x("year")
                    .y("count")
                    .legend("movies")
                    .build(Movie::year);
            MainFrame.create()
                    .display(histogram)
                    .setVisible(true);
        }
    }

    private static void importMoviesFromRemoteIfRequired(Connection connection) throws SQLException {
        if(database.length()>0)return;
        new DatabaseRecorder(connection).put(new RemoteStore(Deserializer::fromTsv).movies());


    }

    private static Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.getAbsolutePath());
        connection.setAutoCommit(false);
        return connection;
    }
}
