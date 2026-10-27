# External Libraries Directory (lib)

Place all external JAR files required for this JavaFX Oracle desktop application in this folder:

1. **JavaFX SDK 17+ JARs** (if not provided via module-path):
   - `javafx.base.jar`
   - `javafx.controls.jar`
   - `javafx.graphics.jar`

2. **Oracle JDBC Driver**:
   - `ojdbc8.jar` or `ojdbc11.jar`

### Compilation & Execution Guide (Plain Java)
```bash
# Compilation (from project root):
javac --module-path lib --add-modules javafx.controls -d bin $(find src -name "*.java")

# Execution:
java --module-path lib --add-modules javafx.controls -cp bin:lib/* com.smartlibrary.App
```

