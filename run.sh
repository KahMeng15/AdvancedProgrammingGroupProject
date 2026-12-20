#!/usr/bin/env bash
set -e

# Change to project root directory
cd "$(dirname "$0")"

# =====================================================================
# Dependency management: verify lib/ contains every jar the app needs,
# downloading any that are missing from Maven Central.
# =====================================================================
MVN=https://repo1.maven.org/maven2
JFX_VERSION=25.0.1        # JavaFX build
# Pick the native-arch classifier: mac-aarch64 on Apple Silicon, mac on Intel
case "$(uname -m)" in
  arm64) JFX_CLASSIFIER=mac-aarch64 ;;
  *)     JFX_CLASSIFIER=mac ;;
esac

REQUIRED_JARS=(
  "$MVN/org/openjfx/javafx-base/$JFX_VERSION/javafx-base-$JFX_VERSION-$JFX_CLASSIFIER.jar"
  "$MVN/org/openjfx/javafx-graphics/$JFX_VERSION/javafx-graphics-$JFX_VERSION-$JFX_CLASSIFIER.jar"
  "$MVN/org/openjfx/javafx-controls/$JFX_VERSION/javafx-controls-$JFX_VERSION-$JFX_CLASSIFIER.jar"
  "$MVN/org/openjfx/javafx-fxml/$JFX_VERSION/javafx-fxml-$JFX_VERSION-$JFX_CLASSIFIER.jar"
  "$MVN/org/kordamp/ikonli/ikonli-core/12.3.1/ikonli-core-12.3.1.jar"
  "$MVN/org/kordamp/ikonli/ikonli-javafx/12.3.1/ikonli-javafx-12.3.1.jar"
  "$MVN/org/kordamp/ikonli/ikonli-fontawesome5-pack/12.3.1/ikonli-fontawesome5-pack-12.3.1.jar"
  "$MVN/com/oracle/database/jdbc/ojdbc11/23.5.0.24.07/ojdbc11-23.5.0.24.07.jar"
)

mkdir -p lib

# A jar is OK only if it exists AND is a valid zip archive. A cancelled or
# interrupted download leaves a truncated file that exists but is corrupt.
is_valid_jar() {
  [ -f "lib/$1" ] && unzip -tq "lib/$1" >/dev/null 2>&1
}

MISSING=()
for url in "${REQUIRED_JARS[@]}"; do
  jar="$(basename "$url")"
  if ! is_valid_jar "$jar"; then
    if [ -f "lib/$jar" ]; then
      echo "=== $jar is corrupt or incomplete (e.g. an interrupted download) — re-downloading ==="
      rm -f "lib/$jar"
    fi
    MISSING+=("$url")
  fi
done

if [ ${#MISSING[@]} -gt 0 ]; then
  echo "=== Missing ${#MISSING[@]} jar(s) in lib/ — downloading ==="
  for url in "${MISSING[@]}"; do
    jar="$(basename "$url")"
    echo "  Downloading $jar ..."
    # Download to a temp file and verify before installing, so a cancelled
    # or failed download never leaves a broken jar in lib/.
    if curl -fsSL --retry 3 -o "lib/$jar.tmp" "$url" && is_valid_jar "$jar.tmp"; then
      mv "lib/$jar.tmp" "lib/$jar"
    else
      rm -f "lib/$jar.tmp"
      echo "" >&2
      echo "ERROR: failed to download or verify $jar" >&2
      echo "       from $url" >&2
      echo "       Check your internet connection, then re-run ./run.sh" >&2
      exit 1
    fi
  done
  echo "=== All dependencies ready (all jars verified) ==="
else
  echo "=== All lib/ jars verified OK ==="
fi

# =====================================================================
# Sanity checks
# =====================================================================
if ! command -v java >/dev/null 2>&1; then
  echo "ERROR: java not found in PATH. Install a JDK 17+ (e.g. Temurin) first." >&2
  exit 1
fi

echo "=== Compiling Smart Library UI ==="
javac --module-path lib --add-modules javafx.controls,org.kordamp.ikonli.core,org.kordamp.ikonli.javafx,org.kordamp.ikonli.fontawesome5 -d bin $(find src -name "*.java")

echo "=== Copying Resources ==="
cp -r resources/* bin/ 2>/dev/null || true

echo "=== Launching UI ==="
java --module-path lib --add-modules javafx.controls,org.kordamp.ikonli.core,org.kordamp.ikonli.javafx,org.kordamp.ikonli.fontawesome5 -cp "bin:lib/*" com.smartlibrary.App
