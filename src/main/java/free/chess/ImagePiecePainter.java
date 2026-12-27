package free.chess;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.image.FilteredImageSource;
import java.awt.image.ImageFilter;
import java.awt.image.RGBImageFilter;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import free.util.IOUtilities;
import free.util.ImageUtilities;
import free.util.TextUtilities;

/**
 * An implementation of <code>PiecePainter</code> which paints images.
 */
public final class ImagePiecePainter implements ResourcePiecePainter {

  private static final PiecePainter whileLoadingDelegate = new DefaultPiecePainter();

  private static final ImageFilter SHADING_FILTER = new ShadingFilter();

  private static volatile boolean asyncImageLoad = false;

  /**
   * Maps square size -> (Piece -> Image or URL before loading).
   */
  private Map<Integer, Map<Piece, Object>> pieceImages;

  /**
   * Same as pieceImages only for shaded images.
   */
  private Map<Integer, Map<Piece, Object>> shadedPieceImages;

  private int maxImageSize = 0;

  private final Map<Integer, ImageDataReceiver> imageDataReceivers = new HashMap<>(2);

  public ImagePiecePainter() {}

  public ImagePiecePainter(Map<Integer, Map<Piece, Image>> pieceImages) {
    int maxSize = 0;
    for (Integer sizeObj : pieceImages.keySet()) {
      int size = sizeObj.intValue();
      if (size <= 0) throw new IllegalArgumentException("Image sizes must be positive");
      if (size > maxSize) maxSize = size;
    }

    if (maxSize == 0) throw new IllegalArgumentException("No sizes in the hashtable");

    this.maxImageSize = maxSize;
    this.pieceImages = new HashMap<>(pieceImages.size());
    this.shadedPieceImages = new HashMap<>(pieceImages.size());

    for (Map.Entry<Integer, Map<Piece, Image>> sizeEntry : pieceImages.entrySet()) {
      Integer size = sizeEntry.getKey();
      Map<Piece, Image> images = sizeEntry.getValue();
      int imagesCount = images.size();
      Map<Piece, Object> normalMap = new HashMap<>(imagesCount);
      Map<Piece, Object> shadedMap = new HashMap<>(imagesCount);

      for (Map.Entry<Piece, Image> entry : images.entrySet()) {
        Piece key = entry.getKey();
        Image image = entry.getValue();
        normalMap.put(key, image);
        shadedMap.put(key, shadeImage(image));
      }

      this.pieceImages.put(size, normalMap);
      this.shadedPieceImages.put(size, shadedMap);
    }
  }

  public static void setAsyncImageLoad(boolean asyncImageLoad) {
    ImagePiecePainter.asyncImageLoad = asyncImageLoad;
  }

  private static Image shadeImage(Image image) {
    return Toolkit.getDefaultToolkit()
        .createImage(new FilteredImageSource(image.getSource(), SHADING_FILTER));
  }

  @Override
  public PiecePainter freshInstance() {
    return this;
  }

  @Override
  public void load(URL baseUrl) throws IOException {
    if (pieceImages != null)
      throw new IllegalStateException("This ImagePiecePainter has already been loaded");

    URL defURL = free.util.IOUtilities.resolveURL(baseUrl, "definition");
    Properties def = IOUtilities.loadProperties(defURL, true);
    if (def == null) throw new IOException("Unable to load " + defURL);

    String ext = def.getProperty("ext", "gif");
    int[] sizes = TextUtilities.parseIntList(def.getProperty("size.list"), " ");

    this.maxImageSize = sizes[sizes.length - 1];
    this.pieceImages = new HashMap<>(sizes.length);
    this.shadedPieceImages = new HashMap<>(sizes.length);

    Piece[] pieces =
        new Piece[] {
          ChessPiece.WHITE_KING,
          ChessPiece.BLACK_KING,
          ChessPiece.WHITE_QUEEN,
          ChessPiece.BLACK_QUEEN,
          ChessPiece.WHITE_ROOK,
          ChessPiece.BLACK_ROOK,
          ChessPiece.WHITE_BISHOP,
          ChessPiece.BLACK_BISHOP,
          ChessPiece.WHITE_KNIGHT,
          ChessPiece.BLACK_KNIGHT,
          ChessPiece.WHITE_PAWN,
          ChessPiece.BLACK_PAWN
        };

    String[] pieceNames =
        new String[] {"wk", "bk", "wq", "bq", "wr", "br", "wb", "bb", "wn", "bn", "wp", "bp"};

    for (int size : sizes) {
      Map<Piece, Object> normal = new HashMap<>(15);
      Map<Piece, Object> shaded = new HashMap<>(15);

      for (int j = 0; j < pieces.length; j++) {
        URL imageUrl = free.util.IOUtilities.resolveURL(baseUrl, size + "/" + pieceNames[j] + "." + ext);
        normal.put(pieces[j], imageUrl);
        shaded.put(pieces[j], imageUrl);
      }

      this.pieceImages.put(Integer.valueOf(size), normal);
      this.shadedPieceImages.put(Integer.valueOf(size), shaded);
    }
  }

  protected int bestFitImageSize(int squareSize) {
    if (squareSize <= 0) throw new IllegalArgumentException("Image size must be positive");

    if (squareSize >= maxImageSize) return maxImageSize;

    if (pieceImages.containsKey(Integer.valueOf(squareSize))) return squareSize;

    for (int i = squareSize; i > 0; i--)
      if (pieceImages.containsKey(Integer.valueOf(i))) return i;

    for (int i = squareSize + 1; i <= maxImageSize; i++)
      if (pieceImages.containsKey(Integer.valueOf(i))) return i;

    throw new Error("This can't happen");
  }

  protected synchronized Map<Piece, Object> loadPieces(int squareSize, boolean shaded, Component target) {
    int imageSize = bestFitImageSize(squareSize);
    Integer sizeKey = Integer.valueOf(imageSize);
    Map<Piece, Object> images = (shaded ? shadedPieceImages : pieceImages).get(sizeKey);
    if (images.values().iterator().next() instanceof Image) {
      return images;
    } else {
      ImageDataReceiver receiver = imageDataReceivers.get(sizeKey);
      if (receiver != null) {
        receiver.addComponentToRepaint(target);
        return null;
      }

      Set<Map.Entry<Piece, Object>> entrySet = images.entrySet();
      Piece[] pieces = new Piece[entrySet.size()];
      URL[] urls = new URL[entrySet.size()];
      int idx = 0;
      for (Map.Entry<Piece, Object> entry : entrySet) {
        pieces[idx] = entry.getKey();
        urls[idx] = (URL) entry.getValue();
        idx++;
      }

      Map<Piece, Object> normalImages = pieceImages.get(sizeKey);
      Map<Piece, Object> shadedImages = shadedPieceImages.get(sizeKey);
      receiver =
          new ImageDataReceiver(
              asyncImageLoad ? target : null, imageSize, normalImages, shadedImages);
      imageDataReceivers.put(sizeKey, receiver);

      if (asyncImageLoad) {
        IOUtilities.loadAsynchronously(urls, pieces, receiver, true);
        return null;
      } else {
        IOUtilities.loadSynchronously(urls, pieces, receiver, true);
        return shaded ? shadedImages : normalImages;
      }
    }
  }

  @Override
  public void paintPiece(
      Piece piece, Graphics g, Component component, Rectangle rect, boolean shaded) {

    int x = rect.x;
    int y = rect.y;
    int width = rect.width;
    int height = rect.height;

    int size = Math.min(width, height);

    Map<Piece, Object> pieces = loadPieces(size, shaded, component);
    if (pieces == null) {
      whileLoadingDelegate.paintPiece(piece, g, component, rect, shaded);
      return;
    }

    Image pieceImage = (Image) pieces.get(piece);
    int pieceWidth = pieceImage.getWidth(null);
    int pieceHeight = pieceImage.getHeight(null);

    g.drawImage(
        pieceImage, x + (width - pieceWidth) / 2, y + (height - pieceHeight) / 2, component);
  }

  private static class ShadingFilter extends RGBImageFilter {

    @Override
    public int filterRGB(int x, int y, int rgb) {
      int alpha = (rgb >> 24) & 0xff;
      int r = (rgb >> 16) & 0xff;
      int g = (rgb >> 8) & 0xff;
      int b = rgb & 0xff;

      r = (r + 128 * 2) / 3;
      g = (g + 128 * 2) / 3;
      b = (b + 128 * 2) / 3;

      return (alpha << 24) | (r << 16) | (g << 8) | b;
    }
  }

  private class ImageDataReceiver implements IOUtilities.DataReceiver {

    private final Map<Piece, Object> normalImages;

    private final Map<Piece, Object> shadedImages;

    private final int imageSize;

    private final Set<Component> componentsToRepaint = new HashSet<>(2);

    public ImageDataReceiver(
        Component componentToRepaint,
        int imageSize,
        Map<Piece, Object> normalImages,
        Map<Piece, Object> shadedImages) {
      this.normalImages = normalImages;
      this.shadedImages = shadedImages;
      this.imageSize = imageSize;
      componentsToRepaint.add(componentToRepaint);
    }

    public void addComponentToRepaint(Component component) {
      componentsToRepaint.add(component);
    }

    @Override
    public void dataRead(URL[] urls, Object id, byte[][] data, IOException[] exceptions) {
      for (IOException exception : exceptions) if (exception != null) return;

      synchronized (ImagePiecePainter.this) {
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Piece[] pieces = (Piece[]) id;
        for (int i = 0; i < data.length; i++) {
          Image normalImage = toolkit.createImage(data[i]);
          Image shadedImage = shadeImage(normalImage);

          ImageUtilities.preload(normalImage);
          ImageUtilities.preload(shadedImage);

          normalImages.put(pieces[i], normalImage);
          shadedImages.put(pieces[i], shadedImage);
        }

        imageDataReceivers.remove(Integer.valueOf(imageSize));

        for (Component component : componentsToRepaint) {
          if (component != null) component.repaint();
        }
      }
    }
  }
}
