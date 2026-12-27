package cz.dejvax.citydecoration;

import net.minecraft.world.item.*;
import java.util.*;

public final class DecorationInventory {
    public static String group(String id) {
        if (id.contains("bench")) return "seating";
        if (id.contains("bin")) return "bins";
        if (id.contains("bicycle")) return "bicycles";
        if (id.contains("lamp")) return "lighting";
        if (id.contains("shelter") || id.contains("canopy")) return "shelters";
        if (id.contains("stop") || id.contains("board") || id.contains("display") || id.contains("bay_sign")) return "information";
        if (id.contains("railing") || id.contains("bollard") || id.contains("post") || id.contains("barrier")) return "protection";
        if (id.contains("tram") || id.contains("wire") || id.contains("catenary") || id.contains("platform")) return "tram";
        return "equipment";
    }
    public static List<Item> items() {
        var result = new ArrayList<Item>(); result.add(CityDecoration.EDITOR);
        for (String group:List.of("information","shelters","seating","bins","bicycles","protection","equipment","lighting","tram"))
            CityDecoration.BLOCKS.forEach((id,block)->{ if (group(id).equals(group)) result.add(block.asItem()); });
        return List.copyOf(result);
    }
    private DecorationInventory() {}
}
