import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

/** The screen of the fletching table, which 26.4 has not: the one of the smithing table with its slots in the middle. */
public class FletchingTexture {

    public static void main(String[] args) throws Exception {
        File folder = new File("src/main/resources/assets/retromcrenewed/textures/gui/container");
        BufferedImage smithing = ImageIO.read(new File(folder, "smithing.png"));
        BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.drawImage(smithing, 0, 0, null);
        graphics.setColor(new Color(0xC6C6C6));
        graphics.fillRect(5, 5, 166, 70);
        graphics.drawImage(smithing.getSubimage(7, 47, 108, 18), 34, 34, null);
        graphics.dispose();
        ImageIO.write(image, "png", new File(folder, "fletching_table.png"));
    }
}
