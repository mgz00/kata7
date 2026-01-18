package software.ulpgc.kata7.app;

import software.ulpgc.kata7.architecture.model.Movie;

public class Deserializer {

    public static Movie fromTsv(String str) {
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
