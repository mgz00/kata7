package software.ulpgc.kata3;

import software.ulpgc.kata3.io.MovieLoader;
import software.ulpgc.kata3.io.RemoteMovieLoader;
import software.ulpgc.kata3.model.Movie;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        MovieLoader loader = new RemoteMovieLoader(Main::fromTsv);
        List<Movie> movies = loader.loadAll();
        Histogram histogram = new HistogramBuilder(movies).build(m -> (m.year() / 10) * 10);
        for(int bin: histogram){
            System.out.println(bin + ":" + histogram.count(bin));
        }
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
