package software.ulpgc.kata4.app;

import software.ulpgc.kata4.architecture.io.Store;
import software.ulpgc.kata4.architecture.model.Movie;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;

public class RemoteStore implements Store {
    private final Function<String, Movie> deserialize;

    public RemoteStore(Function<String, Movie> deserialize) {
        this.deserialize = deserialize;
    }

    @Override
    public Stream<Movie> movies() {
        try {
            return moviesFrom(new URL("https://datasets.imdbws.com/title.basics.tsv.gz"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Stream<Movie> moviesFrom(URL url) throws IOException {
        return moviesFrom(url.openConnection());
    }

    private Stream<Movie> moviesFrom(URLConnection connection) throws IOException {
        return moviesFrom(unzip(connection.getInputStream()));
    }

    private Stream<Movie> moviesFrom(InputStream is) throws IOException {
        return moviesFrom(toReader(is)).onClose(()->close(is));
    }

    private void close(InputStream is) {
        try {
            is.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Stream<Movie> moviesFrom(BufferedReader reader) throws IOException {
        return reader.lines().skip(1).map(deserialize);

    }

    private BufferedReader toReader(InputStream is) {
        return new BufferedReader(new InputStreamReader(is));
    }

    private InputStream unzip(InputStream inputStream) throws IOException {
        return new GZIPInputStream(new BufferedInputStream(inputStream));
    }
}
