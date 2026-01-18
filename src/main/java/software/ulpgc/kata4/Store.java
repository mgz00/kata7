package software.ulpgc.kata4;

import software.ulpgc.kata4.model.Movie;

import java.util.stream.Stream;

public interface Store {
    Stream<Movie> movies();
}
