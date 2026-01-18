package software.ulpgc.kata5.app;

import software.ulpgc.kata5.architecture.viewmodel.Histogram;
import software.ulpgc.kata5.architecture.tasks.HistogramBuilder;
import software.ulpgc.kata5.architecture.model.Movie;

import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {
        MainFrame.create()
                .display(histogramOf(movies()))
                .setVisible(true);
    }
    private static Stream<Movie> movies(){
        return new RemoteStore(Main::fromTsv).movies()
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
    private static Movie fromTsv(String str) {
        return fromTsv(str.split("\t"));
    }

    private static Movie fromTsv(String[] split) {
        return new Movie(split[2],toInt(split[5]),toInt(split[7]));
    }

    private static int toInt(String s) {
        if (s.equals("\\N")) return -1;
        return Integer.parseInt(s);
    }

}
