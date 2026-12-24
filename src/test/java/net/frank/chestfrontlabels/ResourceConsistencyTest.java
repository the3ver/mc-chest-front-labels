package net.frank.chestfrontlabels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ResourceConsistencyTest {

    // Mixin verbietet direkte Zugriffe auf Klassen im Mixin-Paket: dort nur gelistete Mixins
    @Test
    void mixinPackageHoldsExactlyTheListedMixins() throws IOException {
        var config = JsonParser.parseString(
                        Files.readString(Path.of("src/client/resources/chest-front-labels.client.mixins.json")))
                .getAsJsonObject();
        Set<String> listed = new TreeSet<>();
        config.getAsJsonArray("mixins").forEach(e -> listed.add(e.getAsString()));

        Path dir =
                Path.of("src/client/java", config.get("package").getAsString().replace('.', '/'));
        try (Stream<Path> files = Files.list(dir)) {
            Set<String> present = files.map(p -> p.getFileName().toString().replace(".java", ""))
                    .collect(Collectors.toCollection(TreeSet::new));
            assertEquals(listed, present);
        }
    }

    // Wer mit umgeschalteter Stonecutter-Version committet, legt src/ im Stand einer anderen Version ab
    @Test
    void sourcesAreCommittedForMainVersion() throws IOException {
        assertTrue(Files.readString(Path.of("stonecutter.gradle")).contains("stonecutter.active '26.3'"));
    }

    // Ein Leerzeichen zwischen Schrägstrichen und Fragezeichen macht die Versionsweiche zum normalen Kommentar
    @Test
    void stonecutterMarkersSurviveFormatting() throws IOException {
        try (Stream<Path> files = Files.walk(Path.of("src"))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                if (!file.endsWith("ResourceConsistencyTest.java")) {
                    assertFalse(Files.readString(file).contains("// " + "?"), file.toString());
                }
            }
        }
    }

    @Test
    void languageFilesHaveSameKeys() throws IOException {
        assertEquals(langKeys("en_us"), langKeys("de_de"));
    }

    private static Set<String> langKeys(String lang) throws IOException {
        var json = Files.readString(Path.of("src/main/resources/assets/chest-front-labels/lang/" + lang + ".json"));
        return new TreeSet<>(JsonParser.parseString(json).getAsJsonObject().keySet());
    }
}
