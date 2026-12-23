package mekanism.client.render.entity;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import mekanism.client.render.entity.RobitSkinConverter.Img;
import mekanism.common.Mekanism;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.Util;
import org.jetbrains.annotations.Nullable;

/**
 * Looks up the skin of a premium Minecraft account by name (the name given to a robit) and adapts it to the texture of the robit. Everything happens on the client: the
 * skin is downloaded from Mojang in the background and the result is cached until the game is closed, including the names that turned out not to be accounts.
 */
public final class RobitPlayerSkins {

    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private static final ResourceLocation MODEL = Mekanism.rl("models/item/robit.json");
    private static final List<ResourceLocation> ORIGINALS = List.of(Mekanism.rl("textures/entity/robit/robit.png"), Mekanism.rl("textures/entity/robit/robit2.png"));
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private static final Map<String, Entry> CACHE = new ConcurrentHashMap<>();

    private RobitPlayerSkins() {
    }

    private static final class Entry {

        private volatile List<ResourceLocation> textures;
    }

    public static boolean isValidName(String name) {
        return VALID_NAME.matcher(name).matches();
    }

    /**
     * @return The robit textures (one per animation frame) for the account with that name, or {@code null} if it is not known (yet), the name is not an account or the skin
     * could not be downloaded. The first call for a name starts the download.
     */
    @Nullable
    public static List<ResourceLocation> get(String name) {
        if (!isValidName(name)) {
            return null;
        }
        String key = name.toLowerCase(Locale.ROOT);
        Entry entry = CACHE.get(key);
        if (entry == null) {
            entry = new Entry();
            if (CACHE.putIfAbsent(key, entry) == null) {
                Entry started = entry;
                Util.backgroundExecutor().execute(() -> load(key, name, started));
            }
        }
        return entry.textures;
    }

    private static void load(String key, String name, Entry entry) {
        try {
            Img skin = downloadSkin(name);
            if (skin == null) {
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            JsonObject modelJson;
            Resource modelResource = minecraft.getResourceManager().getResourceOrThrow(MODEL);
            try (InputStream stream = modelResource.open(); InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                modelJson = JsonParser.parseReader(reader).getAsJsonObject();
            }
            var model = RobitSkinConverter.parseModel(modelJson);
            List<Img> converted = new ArrayList<>();
            for (ResourceLocation original : ORIGINALS) {
                Img base;
                try (InputStream stream = minecraft.getResourceManager().getResourceOrThrow(original).open(); NativeImage image = NativeImage.read(stream)) {
                    base = fromNative(image);
                }
                converted.add(RobitSkinConverter.convert(skin, base, model));
            }
            //Textures have to be created on the render thread
            minecraft.execute(() -> {
                List<ResourceLocation> textures = new ArrayList<>();
                for (int i = 0; i < converted.size(); i++) {
                    Img img = converted.get(i);
                    NativeImage image = new NativeImage(img.width(), img.height(), false);
                    for (int y = 0; y < img.height(); y++) {
                        for (int x = 0; x < img.width(); x++) {
                            int argb = img.get(x, y);
                            image.setPixelRGBA(x, y, (argb & 0xFF00FF00) | ((argb & 0xFF) << 16) | ((argb >> 16) & 0xFF));
                        }
                    }
                    ResourceLocation id = Mekanism.rl("robit_player_skin/" + key.replaceAll("[^a-z0-9_]", "_") + "_" + i);
                    minecraft.getTextureManager().register(id, new DynamicTexture(image));
                    textures.add(id);
                }
                entry.textures = List.copyOf(textures);
            });
        } catch (Exception e) {
            Mekanism.logger.debug("Could not get the robit skin of {}", name, e);
        }
    }

    private static Img fromNative(NativeImage image) {
        Img img = new Img(image.getWidth(), image.getHeight());
        for (int y = 0; y < img.height(); y++) {
            for (int x = 0; x < img.width(); x++) {
                int abgr = image.getPixelRGBA(x, y);
                img.set(x, y, (abgr & 0xFF00FF00) | ((abgr & 0xFF) << 16) | ((abgr >> 16) & 0xFF));
            }
        }
        return img;
    }

    /**
     * @return The skin of the account or {@code null} if there is no such account (or it can not be reached).
     */
    @Nullable
    private static Img downloadSkin(String name) throws IOException, InterruptedException {
        String profileBody = getString("https://api.mojang.com/users/profiles/minecraft/" + name);
        if (profileBody == null) {
            return null;
        }
        String id = JsonParser.parseString(profileBody).getAsJsonObject().get("id").getAsString();
        String sessionBody = getString("https://sessionserver.mojang.com/session/minecraft/profile/" + id);
        if (sessionBody == null) {
            return null;
        }
        for (var property : JsonParser.parseString(sessionBody).getAsJsonObject().getAsJsonArray("properties")) {
            JsonObject object = property.getAsJsonObject();
            if (object.get("name").getAsString().equals("textures")) {
                String decoded = new String(Base64.getDecoder().decode(object.get("value").getAsString()), StandardCharsets.UTF_8);
                JsonObject textures = JsonParser.parseString(decoded).getAsJsonObject().getAsJsonObject("textures");
                if (textures == null || !textures.has("SKIN")) {
                    return null;
                }
                String url = textures.getAsJsonObject("SKIN").get("url").getAsString();
                //Only accept the official texture server
                if (!url.startsWith("http://textures.minecraft.net/") && !url.startsWith("https://textures.minecraft.net/")) {
                    return null;
                }
                HttpResponse<byte[]> response = HTTP.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15)).build(), HttpResponse.BodyHandlers.ofByteArray());
                if (response.statusCode() != 200) {
                    return null;
                }
                try (NativeImage image = NativeImage.read(response.body())) {
                    if (image.getWidth() != 64 || (image.getHeight() != 64 && image.getHeight() != 32)) {
                        return null;
                    }
                    return fromNative(image);
                }
            }
        }
        return null;
    }

    @Nullable
    private static String getString(String url) throws IOException, InterruptedException {
        HttpResponse<String> response = HTTP.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15)).build(), HttpResponse.BodyHandlers.ofString());
        return response.statusCode() == 200 ? response.body() : null;
    }
}
