# 1. Remove obsolete ThreadDeath checks
sed -i '/instanceof ThreadDeath/d' \
  src/main/java/free/util/SafeRunnable.java \
  src/main/java/free/util/audio/AudioClip.java \
  src/main/java/free/jin/JinApplication.java

# 2. Simplify hasAccessToFileSystem() in BackgroundChooser.java
sed -i '/SecurityManager securityManager =/,/return false;/d' \
  src/main/java/free/util/swing/BackgroundChooser.java

# 3. Simplify securityManagerAllowsFullscreen() in FullscreenPanel.java (and remove unused AWTPermission import)
sed -i '/import java.awt.AWTPermission;/d' src/main/java/free/util/swing/FullscreenPanel.java
sed -i '/SecurityManager sm =/,/return false;/d' src/main/java/free/util/swing/FullscreenPanel.java

# 4. Remove SecurityManager check in BoardPanel.java
sed -i '/System\.getSecurityManager()/d' src/main/java/free/jin/board/BoardPanel.java

# 5. Remove GTK applet workaround in LookAndFeelPrefPanel.java
sed -i '/GTKLookAndFeel/,/PlatformUtils\.isJavaBetterThan("1\.5")) continue;/d' \
  src/main/java/free/jin/ui/LookAndFeelPrefPanel.java
