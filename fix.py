with open("src/main/java/free/util/BrowserControl.java", "r") as f:
    s = f.read()

s = s.replace("import java.applet.AppletContext;\n", "")

old_field = """  /**
   * The context of the applet we're running within, if any.
   */
  private static AppletContext appletContext = null;\n\n"""
assert old_field in s, "Field pattern not found"
s = s.replace(old_field, "")

old_url = """      if (appletContext != null) { // Running in an applet.
        appletContext.showDocument(new URL(url), "_blank");
      } else if (Desktop.isDesktopSupported()) {"""
assert old_url in s, "displayURL pattern not found"
s = s.replace(old_url, "      if (Desktop.isDesktopSupported()) {")

old_mailer = """  public static boolean displayMailer(String address) {
    try {
      if (appletContext == null) {
        if (PlatformUtils.isLinux()) {
          synchronized (BrowserControl.class) {
            if (environment == null) {
              try {
                environment = new Properties();
                Process env = Runtime.getRuntime().exec("env");
                environment.load(env.getInputStream());
              } catch (IOException e) {
              }
            }
          }

          String mailer = environment.getProperty("MAILER");
          if (mailer != null) {
            Runtime.getRuntime().exec(mailer + " " + address);
            return true;
          }
        }
      }
    } catch (IOException e) {
      return false;
    }"""

new_mailer = """  public static boolean displayMailer(String address) {
    try {
      if (PlatformUtils.isLinux()) {
        synchronized (BrowserControl.class) {
          if (environment == null) {
            try {
              environment = new Properties();
              Process env = Runtime.getRuntime().exec("env");
              environment.load(env.getInputStream());
            } catch (IOException e) {
            }
          }
        }

        String mailer = environment.getProperty("MAILER");
        if (mailer != null) {
          Runtime.getRuntime().exec(mailer + " " + address);
          return true;
        }
      }
    } catch (IOException e) {
      return false;
    }"""
assert old_mailer in s, "displayMailer pattern not found"
s = s.replace(old_mailer, new_mailer)

old_setter = """  /**
   * Passes the <code>AppletContext</code> to <code>BrowserControl</code>. That
   * <code>AppletContext</code> will then be used for opening URLs.
   */
  public static void setAppletContext(AppletContext appletContext) {
    BrowserControl.appletContext = appletContext;
  }\n\n"""
assert old_setter in s, "setAppletContext pattern not found"
s = s.replace(old_setter, "")

with open("src/main/java/free/util/BrowserControl.java", "w") as f:
    f.write(s)
