import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Writes the models of mobs of 26.4 to {@code models/entity}. It runs the classes of the game itself, so it needs the client
 * and its libraries on the class path, and the Java version of that game:
 * {@code java -cp "client.jar;libraries/*" tools/EntityModels.java}. A part is
 * {@code {"pose":[x,y,z,angleX,angleY,angleZ,scaleX,scaleY,scaleZ],"cubes":[[u,v,x,y,z,width,height,depth,growX,growY,growZ,mirror]],"children":{}}}.
 */
public class EntityModels {

    private static final String OUT = "src/main/resources/assets/retromcrenewed/models/entity/";
    private static final List<String> LAYERS = Arrays.asList(
        "bat", "chicken_baby", "cold_chicken", "cow", "cow_baby", "cold_cow", "warm_cow", "donkey", "donkey_baby",
        "donkey_saddle", "horse", "horse_armor", "horse_baby", "horse_saddle", "mule", "mule_saddle",
        "skeleton_horse", "skeleton_horse_saddle", "undead_horse_armor", "zombie_horse", "zombie_horse_saddle",
        "ocelot_baby", "pig_baby", "cold_pig", "pig_saddle", "sheep", "sheep_baby", "sheep_wool", "sheep_baby_wool",
        "armadillo", "armadillo_baby", "camel", "camel_baby", "camel_saddle", "villager_baby", "wandering_trader", "wolf_armor", "wolf_baby", "zombie_baby", "zombie_villager_baby", "drowned_baby",
        "drowned_baby_outer", "zombie_baby_helmet", "zombie_baby_chestplate", "zombie_baby_leggings",
        "zombie_baby_boots", "zombie_villager_baby_helmet", "zombie_villager_baby_chestplate",
        "zombie_villager_baby_leggings", "zombie_villager_baby_boots", "drowned_baby_helmet",
        "drowned_baby_chestplate", "drowned_baby_leggings", "drowned_baby_boots", "creaking");

    public static void main(String[] args) throws Exception {
        Map<?, ?> roots = (Map<?, ?>) Class.forName("net.minecraft.client.model.geom.LayerDefinitions")
            .getMethod("createRoots")
            .invoke(null);
        Map<String, Object> layers = new TreeMap<>();
        for (Map.Entry<?, ?> entry : roots.entrySet()) {
            String model = get(entry.getKey(), "model").toString();
            String layer = (String) get(entry.getKey(), "layer");
            String name = model.substring(model.indexOf(':') + 1) + (layer.equals("main") ? "" : "_" + layer);
            layers.put(name.replace('/', '_'), entry.getValue());
        }
        if (args.length > 0) System.out.println(layers.keySet());
        for (String name : LAYERS) {
            Object layer = layers.get(name);
            if (layer == null) {
                System.out.println("There is no " + name);
                continue;
            }
            Object material = get(layer, "material");
            StringBuilder json = new StringBuilder("{\"texture\":[").append(get(material, "xTexSize"))
                .append(',')
                .append(get(material, "yTexSize"))
                .append("],\"root\":");
            write(json, get(get(layer, "mesh"), "root"));
            File file = new File(OUT + name + ".json");
            file.getParentFile()
                .mkdirs();
            Files.write(
                file.toPath(),
                json.append("}\n")
                    .toString()
                    .getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void write(StringBuilder json, Object part) throws Exception {
        Object pose = get(part, "partPose");
        json.append("{\"pose\":[");
        numbers(json, pose, "x", "y", "z", "xRot", "yRot", "zRot", "xScale", "yScale", "zScale");
        json.append(']');
        List<?> cubes = (List<?>) get(part, "cubes");
        if (!cubes.isEmpty()) {
            json.append(",\"cubes\":[");
            for (Object cube : cubes) {
                if (json.charAt(json.length() - 1) == ']') json.append(',');
                json.append('[');
                numbers(json, get(cube, "texCoord"), "u", "v");
                json.append(',');
                numbers(json, get(cube, "origin"), "x", "y", "z");
                json.append(',');
                numbers(json, get(cube, "dimensions"), "x", "y", "z");
                json.append(',');
                numbers(json, get(cube, "grow"), "growX", "growY", "growZ");
                json.append((Boolean) get(cube, "mirror") ? ",1]" : ",0]");
                Object scale = get(cube, "texScale");
                if ((Float) get(scale, "u") != 1.0F || ((java.util.Set<?>) get(cube, "visibleFaces")).size() != 6)
                    System.out.println("A cube with something that is not written: " + json);
            }
            json.append(']');
        }
        Map<?, ?> children = new TreeMap<>((Map<?, ?>) get(part, "children"));
        if (!children.isEmpty()) {
            json.append(",\"children\":{");
            String separator = "";
            for (Map.Entry<?, ?> child : children.entrySet()) {
                json.append(separator)
                    .append('"')
                    .append(child.getKey())
                    .append("\":");
                write(json, child.getValue());
                separator = ",";
            }
            json.append('}');
        }
        json.append('}');
    }

    private static void numbers(StringBuilder json, Object from, String... names) throws Exception {
        String separator = "";
        for (String name : names) {
            String number = String.format(Locale.ROOT, "%.4f", ((Number) get(from, name)).floatValue())
                .replaceAll("0+$", "")
                .replaceAll("\\.$", "");
            json.append(separator)
                .append(number.equals("-0") ? "0" : number);
            separator = ",";
        }
    }

    private static Object get(Object from, String name) throws Exception {
        for (Class<?> type = from.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getName()
                    .equals(name)) continue;
                field.setAccessible(true);
                return field.get(from);
            }
        }
        throw new NoSuchFieldException(from.getClass() + "." + name);
    }
}
