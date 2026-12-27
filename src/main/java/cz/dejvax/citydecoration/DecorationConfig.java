package cz.dejvax.citydecoration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.List;

public record DecorationConfig(List<String> lines, int variant, int rotation) {
    public static final Codec<DecorationConfig> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.STRING.listOf().fieldOf("lines").forGetter(DecorationConfig::lines),
        Codec.intRange(0,3).fieldOf("variant").forGetter(DecorationConfig::variant),
        Codec.intRange(0,3).fieldOf("rotation").forGetter(DecorationConfig::rotation)
    ).apply(i, DecorationConfig::new));
    public static final StreamCodec<RegistryFriendlyByteBuf,DecorationConfig> STREAM = StreamCodec.of(
        (b,c) -> { for (String line:c.lines) b.writeUtf(line,96); b.writeVarInt(c.variant); b.writeVarInt(c.rotation); },
        b -> new DecorationConfig(List.of(b.readUtf(96),b.readUtf(96),b.readUtf(96),b.readUtf(96)),b.readVarInt(),b.readVarInt()));
    public DecorationConfig {
        lines = List.copyOf(lines);
        if (lines.size()!=4 || variant<0 || variant>3 || rotation<0 || rotation>3) throw new IllegalArgumentException("Invalid decoration configuration");
        lines.forEach(BoardText::validate);
    }
}
