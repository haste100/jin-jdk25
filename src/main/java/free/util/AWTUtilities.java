package free.util;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;

/**
 * A collection of AWT related utilities.
 */
public class AWTUtilities {

  public static void centerWindow(Window target, Component parent) {
    target.pack();

    Dimension size = target.getSize();
    Rectangle parentBounds =
        parent == null || !parent.isShowing()
            ? getUsableScreenBounds()
            : new Rectangle(parent.getLocationOnScreen(), parent.getSize());

    target.setLocation(
        parentBounds.x + (parentBounds.width - size.width) / 2,
        parentBounds.y + (parentBounds.height - size.height) / 2);

    forceToScreen(target);
  }

  public static void forceToScreen(Window window) {
    Dimension screenSize = window.getToolkit().getScreenSize();
    Rectangle bounds = window.getBounds();

    bounds.width = Math.min(bounds.width, screenSize.width);
    bounds.height = Math.min(bounds.height, screenSize.height);
    bounds.x = Math.min(Math.max(bounds.x, 0), screenSize.width - bounds.width);
    bounds.y = Math.min(Math.max(bounds.y, 0), screenSize.height - bounds.height);

    window.setBounds(bounds);
  }

  public static Frame frameForComponent(Component component) {
    while (component != null) {
      if (component instanceof Frame) return (Frame) component;
      component = component.getParent();
    }

    return null;
  }

  public static String[] getAvailableFontNames() {
    return GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
  }

  public static int getExtendedFrameState(Frame frame) {
    return frame.getExtendedState();
  }

  public static void setExtendedFrameState(Frame frame, int state) {
    frame.setExtendedState(state);
  }

  public static Rectangle getUsableScreenBounds() {
    GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
    GraphicsDevice gd = ge.getDefaultScreenDevice();
    GraphicsConfiguration gc = gd.getDefaultConfiguration();
    Rectangle bounds = gc.getBounds();
    Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(gc);

    bounds.x += insets.left;
    bounds.y += insets.top;
    bounds.width -= insets.left + insets.right;
    bounds.height -= insets.top + insets.bottom;

    return bounds;
  }

  public static void setContainerEnabled(Container container, boolean enabled) {
    Component[] children = container.getComponents();
    for (Component child : children) {
      child.setEnabled(enabled);
      if (child instanceof Container) setContainerEnabled((Container) child, enabled);
    }
  }

  public static boolean fitsInto(Dimension size1, Dimension size2) {
    return (size1.width <= size2.width) && (size1.height <= size2.height);
  }

  public static Dimension augmentSize(Dimension size, Insets insets) {
    size.width += insets.left + insets.right;
    size.height += insets.top + insets.bottom;

    return size;
  }
}
