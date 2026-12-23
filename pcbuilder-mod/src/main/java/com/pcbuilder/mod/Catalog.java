package com.pcbuilder.mod;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class Catalog {
    /**
     * kind: cpu / mobo / ram
     * sockets: для процессора — список совместимых чипсетов, для материнской платы — "-"
     * ram: тип памяти
     * value: для процессора — максимум ОЗУ в МБ, для планки — объём планки в МБ
     * watts: потребление
     */
    public record Part(String kind, String name, String id, List<String> sockets, String ram, int value, int watts) {}

    public static final List<Part> PARTS = load();

    private Catalog() {}

    public static String label(String kind) {
        return switch (kind) {
            case "cpu" -> "Процессор ";
            case "mobo" -> "Материнская плата ";
            case "ram" -> "ОЗУ ";
            default -> "";
        };
    }

    static String slug(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }

    private static String prefix(String kind) {
        return switch (kind) {
            case "cpu" -> "cpu_";
            case "mobo" -> "mobo_";
            case "ram" -> "ram_";
            default -> kind + "_";
        };
    }

    private static List<Part> load() {
        List<Part> out = new ArrayList<>();
        try (InputStream in = Catalog.class.getResourceAsStream("/pcbuilder/catalog.txt")) {
            if (in == null) return out;
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] f = line.split("\\|");
                String kind = f[0];
                String name = f[1];
                List<String> sockets = Arrays.stream(f[2].split("/")).map(String::trim).toList();
                out.add(new Part(kind, name, prefix(kind) + slug(name), sockets,
                        f[3], Integer.parseInt(f[4]), Integer.parseInt(f[5])));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out;
    }
}
