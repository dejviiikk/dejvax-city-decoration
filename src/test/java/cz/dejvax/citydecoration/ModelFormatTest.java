package cz.dejvax.citydecoration;

import net.minecraft.client.resources.model.cuboid.CuboidModel;
import org.junit.jupiter.api.Test;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class ModelFormatTest {
    @Test void allModelsParseWithMinecraft263ClientDeserializer() throws Exception {
        var root = Path.of("src/main/resources/assets/dejvax_city_decoration/models");
        int count = 0;
        try (var files = Files.walk(root)) {
            for (var file : files.filter(p -> p.toString().endsWith(".json")).toList()) {
                try (var reader = Files.newBufferedReader(file)) {
                    var model = CuboidModel.fromStream(reader);
                    assertTrue(model.geometry()!=null || model.parent()!=null, file.toString());
                    count++;
                }
            }
        }
        assertTrue(count >= 30, "Both world and inventory models must be validated");
    }
}
