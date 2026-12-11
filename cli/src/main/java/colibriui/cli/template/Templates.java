package colibriui.cli.template;

/**
 * Plantillas de proyecto. Cada una usa {@code %s} como unico marcador
 * (package o applicationId segun el caso) y se rellena con formatted().
 */
public final class Templates {
    private Templates() {}

    public static final String MAIN_ACTIVITY = """
        package %s;

        import android.os.Bundle;
        import colibriui.android.AndroidHost;
        import colibriui.core.Screen;
        import colibriui.theme.Themes;

        public final class MainActivity extends AndroidHost {

            @Override
            protected void onCreate(Bundle b) {
                Themes.set(new AppTheme()); // registrar el tema ANTES de super.onCreate
                super.onCreate(b);
            }

            @Override
            protected Screen rootScreen() {
                return new HomeScreen();
            }
        }
        """;

    public static final String HOME_COUNTER = """
        package %s;

        import colibriui.core.Component;
        import colibriui.core.Screen;
        import colibriui.core.State;
        import colibriui.theme.Colors;
        import colibriui.theme.Themes;
        import static colibriui.widgets.UI.*;

        public final class HomeScreen extends Screen {

            private final State<Integer> count = State.of(0);

            @Override
            public void onMount(Runnable rebuild) {
                count.observe(rebuild);
            }

            @Override
            public Component build() {
                return Screen(
                    Header("Mi App"),
                    Scroll(Column(
                        Heading("Hola, colibriUI"),
                        Display(String.valueOf(count.get()), Colors.INDIGO),
                        Row(
                            Danger("−", () -> count.update(n -> n - 1)),
                            Gap(16),
                            Success("+", () -> count.update(n -> n + 1))
                        ),
                        Gap(24),
                        Body("Toca los botones para cambiar el estado.")
                    ).style(Themes.current().content()))
                );
            }
        }
        """;

    public static final String HOME_BLANK = """
        package %s;

        import colibriui.core.Component;
        import colibriui.core.Screen;
        import colibriui.theme.Themes;
        import static colibriui.widgets.UI.*;

        public final class HomeScreen extends Screen {

            @Override
            public Component build() {
                return Screen(
                    Header("Mi App"),
                    Column(
                        Heading("Pantalla en blanco"),
                        Body("Edita HomeScreen.build() para empezar.")
                    ).style(Themes.current().content())
                );
            }
        }
        """;

    public static final String HOME_LIST = """
        package %s;

        import colibriui.android.Icons;
        import colibriui.core.Component;
        import colibriui.core.Screen;
        import colibriui.theme.Themes;
        import static colibriui.widgets.UI.*;

        public final class HomeScreen extends Screen {

            @Override
            public Component build() {
                return Screen(
                    Header("Mi App"),
                    List(
                        Item(Icons.PERSON, "Perfil", "Ver tu cuenta"),
                        Item(Icons.SETTINGS, "Ajustes", "Preferencias"),
                        Item(Icons.HELP, "Ayuda", "Soporte")
                    ).style(Themes.current().content())
                );
            }
        }
        """;

    public static final String APP_THEME = """
        package %s;

        import colibriui.core.Alignment;
        import colibriui.core.Style;
        import colibriui.theme.Theme;
        import static colibriui.theme.Colors.*;
        import static colibriui.theme.StyleBuilders.*;

        /**
         * Personaliza aqui los tokens de tu tema. Sobreescribe los metodos
         * que quieras; el resto usa los valores por defecto de Theme.
         */
        public final class AppTheme extends Theme {

            @Override
            public Style h1() {
                return font(32, true, Alignment.CENTER);
            }

            @Override
            public Style header() {
                return bg(INDIGO_DARK).pad(20);
            }
        }
        """;

    /** %s = applicationId, segundo %s = bloque de uses-permission (puede ser vacio). */
    public static final String MANIFEST = """
        <?xml version="1.0" encoding="utf-8"?>
        <manifest xmlns:android="http://schemas.android.com/apk/res/android"
            package="%s">
        %s
            <application
                android:label="@string/app_name"
                android:icon="@drawable/ic_launcher"
                android:theme="@style/ColibriTheme">
                <activity
                    android:name=".MainActivity"
                    android:windowSoftInputMode="adjustResize"
                    android:exported="true">
                    <intent-filter>
                        <action android:name="android.intent.action.MAIN" />
                        <category android:name="android.intent.category.LAUNCHER" />
                    </intent-filter>
                </activity>
            </application>
        </manifest>
        """;

    /** Tema de ventana: fondo negro para que abrir la app no destelle blanco. */
    public static final String THEMES_XML = """
        <?xml version="1.0" encoding="utf-8"?>
        <resources>
            <style name="ColibriTheme" parent="@android:style/Theme.Material.Light.NoActionBar">
                <item name="android:windowBackground">@android:color/black</item>
            </style>
        </resources>
        """;

    public static final String STRINGS = """
        <?xml version="1.0" encoding="utf-8"?>
        <resources>
            <string name="app_name">%s</string>
        </resources>
        """;

    /** Icono vectorial por defecto: fondo indigo con circulo blanco. */
    public static final String LAUNCHER_ICON = """
        <?xml version="1.0" encoding="utf-8"?>
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="108dp"
            android:height="108dp"
            android:viewportWidth="108"
            android:viewportHeight="108">
            <path
                android:fillColor="#3F51B5"
                android:pathData="M0,0h108v108h-108z" />
            <path
                android:fillColor="#FFFFFF"
                android:pathData="M54,34m-20,0a20,20 0,1 1,40 0a20,20 0,1 1,-40 0" />
            <path
                android:fillColor="#3F51B5"
                android:pathData="M60,44m-6,0a6,6 0,1 1,12 0a6,6 0,1 1,-12 0" />
        </vector>
        """;

    public static final String GITIGNORE = """
        # colibriUI
        build/
        app/build/
        .colibri/
        libs/
        local.properties
        .gradle/
        *.iml
        .idea/
        """;

    public static final String PROJECT_README = """
        # %s

        Proyecto generado con colibriUI (`colibri create`).

        ## Comandos

        ```bash
        colibri run     # compila, instala y lanza en un dispositivo/emulador
        colibri build   # solo compila el APK
        colibri doctor  # diagnostica el entorno
        colibri logs    # stream de logcat
        ```

        ## Estructura

        - `colibri.yaml` — configuracion del proyecto (unica fuente de verdad)
        - `app/src/main/java/.../MainActivity.java` — actividad unica (AndroidHost)
        - `app/src/main/java/.../HomeScreen.java` — tu primera pantalla (Screen)
        - `app/src/main/java/.../AppTheme.java` — tokens del tema
        - `libs/` — jars del framework (copiados al crear el proyecto)

        El pipeline de build es directo (aapt2 + javac + d8 + apksigner), sin Gradle.
        """
        ;
}
