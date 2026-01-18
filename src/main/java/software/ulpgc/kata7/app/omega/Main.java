package software.ulpgc.kata7.app.omega;

import software.ulpgc.kata7.app.Deserializer;
import software.ulpgc.kata7.app.MainFrame;
import software.ulpgc.kata7.app.RemoteStore;
import software.ulpgc.kata7.architecture.viewmodel.Histogram;
import software.ulpgc.kata7.architecture.tasks.HistogramBuilder;
import software.ulpgc.kata7.architecture.model.Movie;

import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {
        MainFrame.create()
                .display(histogramOf(movies()))
                .setVisible(true);
    }
    private static Stream<Movie> movies(){
        return new RemoteStore(Deserializer::fromTsv).movies()
                .filter(m->m.year() > 1930)
                .filter(m->m.year() < 2010);
    }

    private static Histogram histogramOf(Stream<Movie> movies){
        return HistogramBuilder.with(movies)
                .title("movies")
                .x("Year")
                .y("Count")
                .legend("Movies")
                .build(Movie::year);
    }
}
