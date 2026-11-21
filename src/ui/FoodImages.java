package ui;

import dsa.HashTable;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Pictures for food items.
 *
 * 1. If a photo exists in the folder  src/images  (or  images)  with the food name,
 *    for example  zinger-burger.jpg  or  chicken-biryani.png , that photo is used.
 * 2. Otherwise a small illustration is drawn (burger, pizza, plate, drink, dessert).
 *
 * Pictures are kept in our own HashTable so each one is made only once.
 */
public final class FoodImages {

    private static final HashTable<String, ImageIcon> CACHE = new HashTable<>();
    private static final String[] FOLDERS = { "src/images", "images", "../images" };
    private static final String[] EXTENSIONS = { "png", "jpg", "jpeg" };

    private FoodImages() { }

    /** Picture for a food, as a square icon of the given size. */
    public static ImageIcon get(String foodName, String categoryName, int size) {
        String key = slug(foodName) + "@" + size;
        ImageIcon icon = CACHE.get(key);
        if (icon == null) {
            BufferedImage photo = loadPhoto(foodName, size);
            icon = new ImageIcon(photo != null ? photo : draw(foodName, categoryName, size));
            CACHE.put(key, icon);
        }
        return icon;
    }

    /** "Zinger Burger" -> "zinger-burger" */
    public static String slug(String name) {
        return name == null ? "" : name.trim().toLowerCase().replaceAll("[^a-z0-9]+", "-")
                                       .replaceAll("^-|-$", "");
    }

    // =====================================================================
    //  real photos
    // =====================================================================

    private static BufferedImage loadPhoto(String foodName, int size) {
        String slug = slug(foodName);
        for (String folder : FOLDERS) {
            for (String ext : EXTENSIONS) {
                File file = new File(folder, slug + "." + ext);
                if (!file.isFile()) continue;
                try {
                    BufferedImage src = ImageIO.read(file);
                    if (src != null) return coverSquare(src, size);
                } catch (Exception ignored) {
                    // unreadable file: fall back to the drawing
                }
            }
        }
        return null;
    }

    // scale and crop a photo so it fills the square
    private static BufferedImage coverSquare(BufferedImage src, int size) {
        int side = Math.min(src.getWidth(), src.getHeight());
        BufferedImage crop = src.getSubimage((src.getWidth() - side) / 2,
                                             (src.getHeight() - side) / 2, side, side);
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        quality(g);
        g.setClip(new RoundRectangle2D.Double(0, 0, size, size, size * 0.18, size * 0.18));
        g.drawImage(crop, 0, 0, size, size, null);
        g.dispose();
        return out;
    }

    // =====================================================================
    //  drawn illustrations
    // =====================================================================

    private static BufferedImage draw(String foodName, String categoryName, int size) {
        String n = (foodName == null ? "" : foodName).toLowerCase();
        String c = (categoryName == null ? "" : categoryName).toLowerCase();

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        quality(g);
        g.scale(size / 100.0, size / 100.0);          // draw on a 100 x 100 canvas

        if (has(n, "burger", "sandwich", "zinger")) {
            background(g, 0xFFE8C2, 0xFFC27A);  burger(g);
        } else if (has(n, "fries")) {
            background(g, 0xFFE3E0, 0xFF9C8F);  fries(g);
        } else if (has(n, "pizza")) {
            background(g, 0xFFEBC9, 0xFFB35C);  pizza(g);
        } else if (has(n, "shake", "drink", "margarita", "juice", "lassi", "cola", "tea", "coffee")
                   || c.contains("drink")) {
            background(g, 0xD9F2FF, 0x8CCBF0);  glass(g, has(n, "mango") ? 0xFFB300
                    : has(n, "mint", "margarita") ? 0x6FCF6F : 0x6B3A1E);
        } else if (has(n, "jamun", "kheer", "ice", "cake", "sweet") || c.contains("dessert")) {
            background(g, 0xFFE0EC, 0xF59BBB);  dessert(g);
        } else {
            background(g, 0xFFF1CF, 0xF2C46D);  plate(g);
        }
        g.dispose();
        return img;
    }

    private static boolean has(String text, String... words) {
        for (String w : words) if (text.contains(w)) return true;
        return false;
    }

    private static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    private static void fill(Graphics2D g, Shape s, int rgb) {
        g.setColor(new Color(rgb));
        g.fill(s);
    }

    private static void background(Graphics2D g, int top, int bottom) {
        g.setPaint(new GradientPaint(0, 0, new Color(top), 0, 100, new Color(bottom)));
        g.fill(new RoundRectangle2D.Double(0, 0, 100, 100, 18, 18));
    }

    private static void shadow(Graphics2D g, double cx, double cy, double w) {
        g.setColor(new Color(0, 0, 0, 40));
        g.fill(new Ellipse2D.Double(cx - w / 2, cy - 4, w, 8));
    }

    private static void burger(Graphics2D g) {
        shadow(g, 50, 82, 62);
        fill(g, new RoundRectangle2D.Double(22, 66, 56, 14, 12, 12), 0xD99A4E);       // bottom bun
        fill(g, new RoundRectangle2D.Double(20, 55, 60, 11, 6, 6), 0x7A3B1D);         // patty
        Path2D cheese = new Path2D.Double();                                           // cheese
        cheese.moveTo(22, 53); cheese.lineTo(78, 53); cheese.lineTo(70, 61); cheese.lineTo(60, 55);
        cheese.lineTo(50, 62); cheese.lineTo(40, 55); cheese.lineTo(30, 61); cheese.closePath();
        fill(g, cheese, 0xFFC928);
        Path2D lettuce = new Path2D.Double();                                          // lettuce
        lettuce.moveTo(18, 52);
        for (int i = 0; i < 6; i++) lettuce.quadTo(18 + i * 11 + 5.5, 59, 18 + (i + 1) * 11, 52);
        lettuce.lineTo(84, 49); lettuce.lineTo(16, 49); lettuce.closePath();
        fill(g, lettuce, 0x5DB34A);
        Path2D top = new Path2D.Double();                                              // top bun
        top.moveTo(18, 49); top.curveTo(18, 18, 82, 18, 82, 49); top.closePath();
        fill(g, top, 0xE8A95A);
        g.setColor(new Color(0xFFF3D6));                                               // sesame
        for (double[] s : new double[][] { { 38, 33 }, { 50, 27 }, { 62, 33 }, { 45, 40 }, { 58, 41 } }) {
            g.fill(new Ellipse2D.Double(s[0], s[1], 5, 3));
        }
    }

    private static void fries(Graphics2D g) {
        shadow(g, 50, 86, 58);
        g.setColor(new Color(0xFFD23F));
        for (int i = 0; i < 7; i++) {
            double x = 28 + i * 7.5;
            g.fill(new RoundRectangle2D.Double(x, 22 + (i % 3) * 5, 6, 40, 3, 3));
        }
        Path2D box = new Path2D.Double();                                              // red box
        box.moveTo(24, 50); box.lineTo(76, 50); box.lineTo(70, 86); box.lineTo(30, 86); box.closePath();
        fill(g, box, 0xD9272E);
        g.setColor(new Color(0xFFFFFF));
        g.fill(new RoundRectangle2D.Double(38, 60, 24, 12, 8, 8));
        g.setColor(new Color(0xD9272E));
        g.fill(new Ellipse2D.Double(45, 63, 10, 6));
    }

    private static void pizza(Graphics2D g) {
        shadow(g, 50, 86, 64);
        Path2D slice = new Path2D.Double();                                            // slice
        slice.moveTo(50, 84); slice.lineTo(16, 26);
        slice.quadTo(50, 8, 84, 26); slice.closePath();
        fill(g, slice, 0xE7A24B);                                                      // crust colour
        Path2D cheese = new Path2D.Double();
        cheese.moveTo(50, 76); cheese.lineTo(23, 31);
        cheese.quadTo(50, 17, 77, 31); cheese.closePath();
        fill(g, cheese, 0xFFD25E);
        g.setColor(new Color(0xC8321F));                                               // pepperoni
        for (double[] p : new double[][] { { 50, 33 }, { 38, 40 }, { 62, 40 }, { 50, 52 }, { 50, 66 } }) {
            g.fill(new Ellipse2D.Double(p[0] - 6, p[1] - 6, 12, 12));
        }
        g.setColor(new Color(0x4F8F3A));                                               // basil
        g.fill(new Ellipse2D.Double(34, 48, 6, 4));
        g.fill(new Ellipse2D.Double(60, 53, 6, 4));
    }

    private static void plate(Graphics2D g) {
        shadow(g, 50, 84, 74);
        fill(g, new Ellipse2D.Double(12, 38, 76, 44), 0xFFFFFF);                       // plate
        fill(g, new Ellipse2D.Double(20, 44, 60, 32), 0xEFEFEF);
        Path2D rice = new Path2D.Double();                                             // rice mound
        rice.moveTo(26, 64); rice.curveTo(28, 32, 72, 32, 74, 64); rice.closePath();
        fill(g, rice, 0xF2B544);
        g.setColor(new Color(0xD9531E));                                               // spice / meat
        for (double[] p : new double[][] { { 40, 50 }, { 54, 46 }, { 60, 58 }, { 46, 60 } }) {
            g.fill(new RoundRectangle2D.Double(p[0], p[1], 9, 7, 4, 4));
        }
        g.setColor(new Color(0x6BAF4A));                                               // coriander
        g.fill(new Ellipse2D.Double(48, 40, 5, 4));
        g.setColor(new Color(255, 255, 255, 150));                                     // steam
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            Path2D s = new Path2D.Double();
            s.moveTo(38 + i * 12, 30); s.curveTo(34 + i * 12, 24, 42 + i * 12, 20, 38 + i * 12, 12);
            g.draw(s);
        }
    }

    private static void glass(Graphics2D g, int liquidRgb) {
        shadow(g, 50, 88, 46);
        g.setColor(new Color(0xE23A3A));                                               // straw
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(56, 10, 52, 54));
        g.setStroke(new BasicStroke(1f));
        Path2D glass = new Path2D.Double();
        glass.moveTo(28, 22); glass.lineTo(72, 22); glass.lineTo(66, 86); glass.lineTo(34, 86); glass.closePath();
        g.setColor(new Color(255, 255, 255, 140));
        g.fill(glass);
        Path2D liquid = new Path2D.Double();
        liquid.moveTo(30, 36); liquid.lineTo(70, 36); liquid.lineTo(65.5, 84); liquid.lineTo(34.5, 84);
        liquid.closePath();
        fill(g, liquid, liquidRgb);
        g.setColor(new Color(255, 255, 255, 170));                                     // ice
        g.fill(new RoundRectangle2D.Double(38, 42, 12, 12, 4, 4));
        g.fill(new RoundRectangle2D.Double(52, 52, 11, 11, 4, 4));
        g.setColor(new Color(255, 255, 255, 110));                                     // shine
        g.fill(new RoundRectangle2D.Double(32, 28, 4, 46, 3, 3));
        g.setColor(new Color(0x9AA7B3));
        g.setStroke(new BasicStroke(2f));
        g.draw(glass);
    }

    private static void dessert(Graphics2D g) {
        shadow(g, 50, 86, 62);
        Path2D bowl = new Path2D.Double();                                             // bowl
        bowl.moveTo(20, 52); bowl.lineTo(80, 52); bowl.curveTo(80, 84, 20, 84, 20, 52); bowl.closePath();
        fill(g, bowl, 0xFFFFFF);
        g.setColor(new Color(0xE9C9D6));
        g.fill(new RoundRectangle2D.Double(20, 50, 60, 5, 4, 4));
        fill(g, new Ellipse2D.Double(28, 26, 44, 34), 0xC8683A);                       // gulab jamun balls
        g.setColor(new Color(0xA24E26));
        g.fill(new Ellipse2D.Double(40, 32, 12, 12));
        g.setColor(new Color(0xE0894F));
        g.fill(new Ellipse2D.Double(52, 34, 10, 10));
        g.setColor(new Color(0xE23A55));                                               // cherry
        g.fill(new Ellipse2D.Double(45, 14, 10, 10));
        g.setColor(new Color(0x4F8F3A));
        g.setStroke(new BasicStroke(1.6f));
        g.draw(new Line2D.Double(50, 14, 54, 6));
    }
}
