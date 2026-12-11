package colibriui.android;

/**
 * Iconos del framework mapeados a drawables nativos de Android
 * ({@code android.R.drawable.*}), para no depender de recursos de la app.
 *
 * <p>El set del framework es limitado; cualquier funcion que acepte un
 * {@code int iconRes} tambien acepta tu propio {@code R.drawable.*}:
 * <pre>{@code
 * Item(R.drawable.ic_perfil, "Perfil", "Ver tu cuenta")
 * }</pre>
 */
public final class Icons {
    private Icons() {}

    public static final int ADD      = android.R.drawable.ic_menu_add;
    public static final int BACK     = android.R.drawable.ic_menu_revert;
    public static final int PERSON   = android.R.drawable.sym_contact_card;
    public static final int SETTINGS = android.R.drawable.ic_menu_preferences;
    public static final int HELP     = android.R.drawable.ic_menu_help;
    public static final int SEARCH   = android.R.drawable.ic_menu_search;
    public static final int EDIT     = android.R.drawable.ic_menu_edit;
    public static final int DELETE   = android.R.drawable.ic_menu_delete;
    public static final int SAVE     = android.R.drawable.ic_menu_save;
    public static final int SHARE    = android.R.drawable.ic_menu_share;
    public static final int CAMERA   = android.R.drawable.ic_menu_camera;
    public static final int GALLERY  = android.R.drawable.ic_menu_gallery;
    public static final int CALL     = android.R.drawable.sym_action_call;
    public static final int EMAIL    = android.R.drawable.sym_action_email;
    public static final int CHAT     = android.R.drawable.sym_action_chat;
    public static final int CLOSE    = android.R.drawable.ic_menu_close_clear_cancel;
    public static final int MORE     = android.R.drawable.ic_menu_more;
    public static final int INFO     = android.R.drawable.ic_dialog_info;
    public static final int ALERT    = android.R.drawable.ic_dialog_alert;
    public static final int CALENDAR = android.R.drawable.ic_menu_my_calendar;
    public static final int LOCATION = android.R.drawable.ic_menu_mylocation;
    public static final int HISTORY  = android.R.drawable.ic_menu_recent_history;
    public static final int MAP      = android.R.drawable.ic_menu_mapmode;
    public static final int VIEW     = android.R.drawable.ic_menu_view;
    public static final int SEND     = android.R.drawable.ic_menu_send;
    public static final int UPLOAD   = android.R.drawable.ic_menu_upload;
    public static final int TODAY    = android.R.drawable.ic_menu_today;
    public static final int ZOOM     = android.R.drawable.ic_menu_zoom;
    public static final int SORT     = android.R.drawable.ic_menu_sort_by_size;
}
