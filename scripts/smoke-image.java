// Puts screenshots side by side in one PNG, scaled to the same height with a small transparent gap:
// the release notes' picture of the sample app's Form tab on iOS, desktop and Android.
//
//   java scripts/smoke-image.java <output.png> <screenshot.png>...
//
// The JDK, which every build here needs, has everything this takes (PNG reading and writing,
// smooth scaling), so it runs the same on a laptop and on any CI runner. Fails, leaving no
// output, if a screenshot is missing, is not an image, is blank (a single colour or nearly), or is
// under MIN_HEIGHT pixels tall (every panel is scaled to the smallest height, so one low-resolution
// screenshot, such as a small default emulator, would make the whole picture small).
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;

class SmokeImage {
    static final int GAP = 32;
    static final int MIN_HEIGHT = 1200;

    public static void main(String[] args) throws Exception {
        // No Dock icon or window server on macOS: this only draws into memory.
        System.setProperty("java.awt.headless", "true");
        if (args.length < 2) fail("Usage: java scripts/smoke-image.java <output.png> <screenshot.png>...");
        File output = new File(args[0]);
        // An earlier run's image must not stay behind if this one fails.
        if (output.exists() && !output.delete()) fail("Cannot replace " + output);

        List<BufferedImage> screenshots = new ArrayList<>();
        for (int i = 1; i < args.length; i++) {
            File file = new File(args[i]);
            if (!file.isFile()) fail("Missing screenshot: " + file);
            BufferedImage image = ImageIO.read(file);
            if (image == null) fail("Not an image: " + file);
            int colours = colours(image);
            if (colours <= 8) fail("Blank screenshot (" + colours + " colours): " + file);
            if (image.getHeight() < MIN_HEIGHT) {
                fail("Screenshot under " + MIN_HEIGHT + " px tall (" + image.getWidth() + "x" + image.getHeight() + "): " + file);
            }
            screenshots.add(image);
            System.out.println(file + ": " + image.getWidth() + "x" + image.getHeight());
        }

        // The smallest height, so nothing is enlarged.
        int height = screenshots.stream().mapToInt(BufferedImage::getHeight).min().getAsInt();
        List<BufferedImage> scaled = new ArrayList<>();
        int width = -GAP;
        for (BufferedImage image : screenshots) {
            BufferedImage s = scale(image, height);
            scaled.add(s);
            width += s.getWidth() + GAP;
        }
        BufferedImage combined = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        var graphics = combined.createGraphics();
        int x = 0;
        for (BufferedImage image : scaled) {
            graphics.drawImage(image, x, 0, null);
            x += image.getWidth() + GAP;
        }
        graphics.dispose();

        File parent = output.getAbsoluteFile().getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs()) fail("Cannot create " + parent);
        if (!ImageIO.write(combined, "png", output)) fail("No PNG writer");
        BufferedImage written = ImageIO.read(output);
        if (written == null || written.getWidth() != width || written.getHeight() != height) {
            output.delete();
            fail("The written image does not read back as " + width + "x" + height + ": " + output);
        }
        System.out.println(output + ": " + width + "x" + height);
    }

    /** Scales {@code image} down to {@code height}: bilinear, in steps of at most half, so no detail is skipped. */
    static BufferedImage scale(BufferedImage image, int height) {
        int targetWidth = Math.max(1, Math.round((float) image.getWidth() * height / image.getHeight()));
        BufferedImage current = image;
        while (current.getHeight() != height) {
            int h = Math.max(height, current.getHeight() / 2);
            int w = h == height ? targetWidth : Math.max(targetWidth, current.getWidth() / 2);
            BufferedImage next = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            var graphics = next.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.drawImage(current, 0, 0, w, h, null);
            graphics.dispose();
            current = next;
        }
        return current;
    }

    /** The number of distinct colours in a sample of the pixels (every 97th), as scripts/verify-samples.sh counts them. */
    static int colours(BufferedImage image) {
        Set<Integer> colours = new HashSet<>();
        long pixels = (long) image.getWidth() * image.getHeight();
        for (long i = 0; i < pixels; i += 97) {
            colours.add(image.getRGB((int) (i % image.getWidth()), (int) (i / image.getWidth())));
        }
        return colours.size();
    }

    static void fail(String message) {
        System.err.println(message);
        System.exit(1);
    }
}
