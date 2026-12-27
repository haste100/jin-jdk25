package free.util;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Lists and categorizes (some of) the encodings (charsets) available in the JVM.
 *
 * @author Maryanovsky Alexander
 */
public class Encodings {

  private static final Localization l10n = LocalizationService.getForClass(Encodings.class);

  private static final List<String> CATEGORIES = new LinkedList<>();

  private static final Map<String, List<Charset>> CATEGORIES_TO_ENCODINGS = new TreeMap<>();

  private static final Map<String, String> CATEGORIES_TO_NAMES = new TreeMap<>();

  static {
    try {
      Properties props =
          IOUtilities.loadProperties(Encodings.class.getResourceAsStream("charsets.properties"));
      for (Map.Entry<Object, Object> entry : props.entrySet()) {
        String categoryKey = (String) entry.getKey();
        String[] aliases = TextUtilities.parseStringList((String) entry.getValue(), ", ");
        List<Charset> encodings = new LinkedList<>();
        for (String alias : aliases) {
          if (Charset.isSupported(alias)) encodings.add(Charset.forName(alias));
        }

        CATEGORIES.add(categoryKey);
        CATEGORIES_TO_ENCODINGS.put(categoryKey, encodings);
        CATEGORIES_TO_NAMES.put(categoryKey, l10n.getString(categoryKey + ".name"));
      }

      Collections.sort(
          CATEGORIES,
          new Comparator<String>() {
            @Override
            public int compare(String c1, String c2) {
              String n1 = CATEGORIES_TO_NAMES.get(c1);
              String n2 = CATEGORIES_TO_NAMES.get(c2);
              return n1.compareToIgnoreCase(n2);
            }
          });

    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static List<String> categories() {
    return Collections.unmodifiableList(CATEGORIES);
  }

  public static Map<String, List<Charset>> categoriesToEncodings() {
    return Collections.unmodifiableMap(CATEGORIES_TO_ENCODINGS);
  }

  public static Map<String, String> categoriesToNames() {
    return Collections.unmodifiableMap(CATEGORIES_TO_NAMES);
  }
}
