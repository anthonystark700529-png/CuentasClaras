package com.lor76.mediacenter;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.LinearGradient;
import android.widget.CheckBox;
import android.widget.HorizontalScrollView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import androidx.media3.common.C;
import androidx.media3.ui.TrackSelectionDialogBuilder;
import java.util.concurrent.ExecutorService;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.Player;
import androidx.media3.session.MediaController;
import androidx.media3.session.SessionToken;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.PlayerView;

import com.google.common.util.concurrent.ListenableFuture;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

/**
 * LOR76 Media Center para Android: archivos (vídeo y música), radio de España y enlaces de streaming,
 * con la estética LOR76 (rayado gris, botones oscuros con letras verdes).
 */
public class MainActivity extends Activity {

    // ---------- colores LOR76 ----------
    static final int VERDE = 0xFF5DFF3A, VERDE_F = 0xFF39FF14, MENTA = 0xFF64EBA5, TXT = 0xFFE8ECEF,
            GRIS = 0xFFAAB2B9, BORDE = 0xFF50575E;

    static final int PICK_FILES = 1, PICK_FOLDER = 2;

    // ---------- radio y streaming ----------
    static final String[][] EMISORAS = {
            {"Cadena SER", "Cadena SER", "SER", "#b0122b"}, {"COPE", "COPE", "COPE", "#0b4ea2"},
            {"Onda Cero", "Onda Cero", "OC", "#e2001a"}, {"RNE Radio Nacional", "Radio Nacional", "RNE", "#1d3f8f"},
            {"Radio 3", "Radio 3", "R3", "#e5007d"}, {"Radio Clásica", "Radio Clasica", "RC", "#7a1f3d"},
            {"Radio 5", "Radio 5", "R5", "#00804f"}, {"esRadio", "esRadio", "es", "#c4161c"},
            {"Radio Marca", "Radio Marca", "MARCA", "#d40019"}, {"LOS40", "Los40", "40", "#111111"},
            {"LOS40 Classic", "Los40 Classic", "40C", "#3a3a3a"}, {"Cadena 100", "Cadena 100", "100", "#e30613"},
            {"Europa FM", "Europa FM", "EFM", "#0094d9"}, {"Rock FM", "Rock FM", "ROCK", "#222222"},
            {"Cadena Dial", "Cadena Dial", "DIAL", "#d6006f"}, {"Kiss FM", "Kiss FM", "KISS", "#e4007b"},
            {"Megastar FM", "Megastar", "MEGA", "#6c2dc7"}, {"Melodía FM", "Melodia FM", "MEL", "#b8860b"},
            {"Hit FM", "Hit FM", "HIT", "#ff6a00"}, {"RAC1", "RAC1", "RAC1", "#e30613"},
            {"Catalunya Ràdio", "Catalunya Radio", "CR", "#c8102e"}, {"Flaix FM", "Flaix FM", "FLAIX", "#00a3e0"},
            {"Canal Sur Radio", "Canal Sur Radio", "CSR", "#0a7d3b"}, {"Radio Euskadi", "Radio Euskadi", "RE", "#0057a8"},
            {"Radio Galega", "Radio Galega", "RG", "#004b93"}, {"À Punt Ràdio", "A Punt", "AP", "#ff5a00"}};
    static final String[][] STREAMING = {
            {"YouTube", "https://www.youtube.com", "YT", "#e00000"},
            {"YouTube Music", "https://music.youtube.com", "YTM", "#c4161c"},
            {"Spotify", "https://open.spotify.com", "SP", "#1db954"},
            {"Tidal", "https://listen.tidal.com", "TIDAL", "#111111"},
            {"Apple Music", "https://music.apple.com/es/", "AM", "#fa2d48"},
            {"Amazon Music", "https://music.amazon.es", "AMZ", "#25d1da"},
            {"Deezer", "https://www.deezer.com/es/", "DZ", "#a238ff"},
            {"Qobuz", "https://play.qobuz.com", "QZ", "#0070ef"},
            {"SoundCloud", "https://soundcloud.com", "SC", "#ff5500"},
            {"Bandcamp", "https://bandcamp.com", "BC", "#1da0c3"}};
    static final String[] SERVIDORES = {"https://de1.api.radio-browser.info", "https://nl1.api.radio-browser.info",
            "https://at1.api.radio-browser.info", "http://all.api.radio-browser.info"};

    static class Tarjeta {
        String nombre, busca, siglas, color, url, logo, detalle;
        Bitmap bmp;
        Tarjeta(String n, String b, String s, String c) { nombre = n; busca = b; siglas = s; color = c; }
    }

    static class Pista {
        String titulo; Uri uri;
        Pista(String t, Uri u) { titulo = t; uri = u; }
    }

    // ---------- estado ----------
    MediaController ctl;
    ListenableFuture<MediaController> futuro;
    PlayerView pv;
    LinearLayout cabecera, pestanas, contenido;
    FrameLayout panelPlayer;
    View paneArchivos, paneRadio, paneStream;
    Button bArch, bRadio, bStream;
    TextView estado;
    final List<Pista> lista = new ArrayList<>();
    BaseAdapter adLista;
    final List<Tarjeta> emisoras = new ArrayList<>();
    final List<Tarjeta> servicios = new ArrayList<>();
    BaseAdapter adRadio, adStream;
    boolean pantallaCompleta = false;
    final ExecutorService red = Executors.newFixedThreadPool(4);
    final Handler ui = new Handler(Looper.getMainLooper());
    final LruCache<String, Bitmap> logos = new LruCache<>(80);
    Uri pendiente;
    String textoCompartido;
    final ExecutorService bajadas = Executors.newSingleThreadExecutor();
    LinearLayout barra, bienvenida;
    SeekBar barraTiempo;
    TextView tAct, tTot;
    Boton bPlay;
    Button bRepetir, bDescargar;
    String enlaceActual;
    boolean arrastrando = false;
    final Runnable tic = new Runnable() {
        public void run() { pintarTiempo(); ui.postDelayed(this, 500); }
    };

    // ======================================================================================
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(0xFF1C1F22);
            getWindow().setNavigationBarColor(0xFF1C1F22);
        }
        for (String[] e : EMISORAS) emisoras.add(new Tarjeta(e[0], e[1], e[2], e[3]));
        for (String[] s : STREAMING) { Tarjeta t = new Tarjeta(s[0], s[1], s[2], s[3]); t.url = s[1]; servicios.add(t); }
        construir();
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }
        recibir(getIntent());
    }

    @Override
    protected void onStart() {
        super.onStart();
        SessionToken token = new SessionToken(this, new ComponentName(this, PlaybackService.class));
        futuro = new MediaController.Builder(this, token).buildAsync();
        futuro.addListener(() -> {
            try {
                ctl = futuro.get();
                pv.setPlayer(ctl);
                ctl.addListener(new Player.Listener() {
                    @Override
                    public void onMediaItemTransition(MediaItem item, int reason) { refrescarEstado(); }
                    @Override
                    public void onIsPlayingChanged(boolean playing) { refrescarEstado(); }
                    @Override
                    public void onPlaybackStateChanged(int st) { refrescarEstado(); }
                });
                refrescarEstado();
                if (pendiente != null) { anadir(Collections.singletonList(pendiente), true); pendiente = null; }
                if (textoCompartido != null) { String t = textoCompartido; textoCompartido = null; abrirDescargador(t); }
                ui.removeCallbacks(tic);
                ui.post(tic);
            } catch (Exception e) {
                toast("No se pudo iniciar el reproductor");
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @Override
    protected void onStop() {
        ui.removeCallbacks(tic);
        pv.setPlayer(null);
        if (futuro != null) MediaController.releaseFuture(futuro);
        ctl = null;
        super.onStop();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        recibir(intent);
    }

    void recibir(Intent i) {
        if (i != null && Intent.ACTION_SEND.equals(i.getAction())) {
            String t = i.getStringExtra(Intent.EXTRA_TEXT);
            String url = extraerEnlace(t);
            if (url != null) {
                if (ctl != null) abrirDescargador(url); else textoCompartido = url;
            }
            return;
        }
        if (i != null && Intent.ACTION_VIEW.equals(i.getAction()) && i.getData() != null) {
            if (ctl != null) anadir(Collections.singletonList(i.getData()), true);
            else pendiente = i.getData();
        }
    }

    // ======================================================================================
    //  Interfaz
    // ======================================================================================
    int dp(float v) { return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()); }

    Drawable rayado() {
        Bitmap t = BitmapFactory.decodeResource(getResources(), R.drawable.raya);
        BitmapDrawable d = new BitmapDrawable(getResources(), t);
        d.setTileModeXY(Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        return d;
    }

    GradientDrawable fondoBoton(boolean pulsado) {
        GradientDrawable g = pulsado
                ? new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF4FD048, 0xFF2FAE28})
                : new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF4B5157, 0xFF2C3034, 0xFF1C1F22});
        g.setCornerRadius(dp(9));
        g.setStroke(dp(1), pulsado ? VERDE_F : BORDE);
        return g;
    }

    Button pill(String txt, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(txt);
        b.setAllCaps(false);
        b.setTextColor(VERDE);
        b.setTextSize(15);
        b.setPadding(dp(14), dp(6), dp(14), dp(6));
        b.setMinHeight(dp(44));
        b.setMinimumHeight(dp(44));
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, fondoBoton(true));
        s.addState(new int[]{android.R.attr.state_selected}, fondoBoton(true));
        s.addState(new int[]{}, fondoBoton(false));
        b.setBackground(s);
        b.setOnClickListener(l);
        if (Build.VERSION.SDK_INT >= 21) b.setStateListAnimator(null);
        return b;
    }

    LinearLayout.LayoutParams lp(int w, int h, float peso) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h, peso);
        p.setMargins(dp(4), dp(4), dp(4), dp(4));
        return p;
    }

    void construir() {
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setBackground(rayado());

        // cabecera: LOR76 | MEDIA CENTER
        cabecera = new LinearLayout(this);
        cabecera.setGravity(Gravity.CENTER_VERTICAL);
        cabecera.setPadding(dp(14), dp(10), dp(14), dp(8));
        TextView logo = new TextView(this);
        logo.setText("LOR76");
        logo.setTextColor(MENTA);
        logo.setTextSize(24);
        logo.setTypeface(Typeface.DEFAULT_BOLD);
        View sep = new View(this);
        sep.setBackgroundColor(BORDE);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(1), dp(28));
        sp.setMargins(dp(12), 0, dp(12), 0);
        TextView tit = new TextView(this);
        tit.setText("MEDIA CENTER");
        tit.setTextColor(TXT);
        tit.setTextSize(19);
        tit.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        if (Build.VERSION.SDK_INT >= 21) tit.setLetterSpacing(0.25f);
        cabecera.addView(logo);
        cabecera.addView(sep, sp);
        cabecera.addView(tit);
        raiz.addView(cabecera);

        // reproductor (16:9; en pantalla completa ocupa todo)
        panelPlayer = new FrameLayout(this);
        panelPlayer.setBackgroundColor(Color.BLACK);
        pv = new PlayerView(this);
        pv.setShowSubtitleButton(true);
        pv.setShowShuffleButton(true);
        pv.setKeepScreenOn(true);
        pv.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT);
        pv.setDefaultArtwork(ContextCompat.getDrawable(this, R.drawable.logo_grande));
        pv.setControllerShowTimeoutMs(3500);
        pv.setUseController(false);
        pv.setFullscreenButtonClickListener(full -> ponerPantallaCompleta(full));
        panelPlayer.addView(pv, new FrameLayout.LayoutParams(-1, -1));
        bienvenida = crearBienvenida();
        panelPlayer.addView(bienvenida, new FrameLayout.LayoutParams(-1, -1));
        raiz.addView(panelPlayer, new LinearLayout.LayoutParams(-1, altoReproductor()));
        barra = crearBarra();
        raiz.addView(barra);

        estado = new TextView(this);
        estado.setTextColor(VERDE);
        estado.setTextSize(14);
        estado.setPadding(dp(14), dp(6), dp(14), 0);
        estado.setSingleLine(true);
        raiz.addView(estado);

        // pestañas
        pestanas = new LinearLayout(this);
        pestanas.setPadding(dp(8), dp(4), dp(8), dp(2));
        bArch = pill("🎞 Archivos", v -> mostrar(0));
        bRadio = pill("📻 Radio", v -> mostrar(1));
        bStream = pill("🌐 Streaming", v -> mostrar(2));
        pestanas.addView(bArch, lp(0, -2, 1));
        pestanas.addView(bRadio, lp(0, -2, 1));
        pestanas.addView(bStream, lp(0, -2, 1));
        raiz.addView(pestanas);

        contenido = new LinearLayout(this);
        contenido.setOrientation(LinearLayout.VERTICAL);
        FrameLayout pila = new FrameLayout(this);
        paneArchivos = crearArchivos();
        paneRadio = crearRadio();
        paneStream = crearStreaming();
        pila.addView(paneArchivos);
        pila.addView(paneRadio);
        pila.addView(paneStream);
        contenido.addView(pila, new LinearLayout.LayoutParams(-1, -1));
        raiz.addView(contenido, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(raiz);
        mostrar(0);
    }

    int altoReproductor() {
        int w = getResources().getDisplayMetrics().widthPixels;
        int h = getResources().getDisplayMetrics().heightPixels;
        int alto = w * 9 / 16;
        return Math.min(alto, (int) (h * 0.45));
    }

    void mostrar(int i) {
        paneArchivos.setVisibility(i == 0 ? View.VISIBLE : View.GONE);
        paneRadio.setVisibility(i == 1 ? View.VISIBLE : View.GONE);
        paneStream.setVisibility(i == 2 ? View.VISIBLE : View.GONE);
        bArch.setSelected(i == 0);
        bRadio.setSelected(i == 1);
        bStream.setSelected(i == 2);
        bArch.setTextColor(i == 0 ? Color.WHITE : VERDE);
        bRadio.setTextColor(i == 1 ? Color.WHITE : VERDE);
        bStream.setTextColor(i == 2 ? Color.WHITE : VERDE);
        if (i == 1) cargarRadios();
    }

    // ---------------------------------------------------------------- Archivos
    View crearArchivos() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(8), 0, dp(8), dp(8));
        LinearLayout fila = new LinearLayout(this);
        fila.addView(pill("Abrir archivos", v -> abrirArchivos()), lp(0, -2, 1));
        fila.addView(pill("Abrir carpeta", v -> abrirCarpeta()), lp(0, -2, 1));
        fila.addView(pill("Vaciar", v -> vaciar()), lp(-2, -2, 0));
        p.addView(fila);
        ListView lv = new ListView(this);
        lv.setDivider(null);
        lv.setCacheColorHint(Color.TRANSPARENT);
        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(0xCC121416);
        fondo.setStroke(dp(1), 0xFF5A6168);
        fondo.setCornerRadius(dp(10));
        lv.setBackground(fondo);
        lv.setPadding(dp(4), dp(4), dp(4), dp(4));
        adLista = new BaseAdapter() {
            public int getCount() { return lista.size(); }
            public Object getItem(int i) { return lista.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View v, ViewGroup g) {
                TextView t = v instanceof TextView ? (TextView) v : new TextView(MainActivity.this);
                t.setPadding(dp(12), dp(12), dp(12), dp(12));
                t.setTextSize(15);
                t.setSingleLine(true);
                boolean act = ctl != null && ctl.getCurrentMediaItemIndex() == i && esLista();
                String n = lista.get(i).titulo;
                t.setText((esAudio(n) ? "🎵  " : "🎞  ") + n);
                t.setTextColor(act ? VERDE_F : TXT);
                t.setBackgroundColor(act ? 0x2E39FF14 : Color.TRANSPARENT);
                return t;
            }
        };
        lv.setAdapter(adLista);
        lv.setOnItemClickListener((AdapterView<?> a, View v, int i, long id) -> tocarLista(i));
        lv.setOnItemLongClickListener((a, v, i, id) -> {
            lista.remove(i);
            recargarLista(-1);
            toast("Quitado de la lista");
            return true;
        });
        TextView vacio = new TextView(this);
        vacio.setText("Abre vídeos (MKV, MP4…) o música (MP3, FLAC, M4A…).\nMantén pulsado un elemento para quitarlo.");
        vacio.setTextColor(GRIS);
        vacio.setGravity(Gravity.CENTER);
        vacio.setPadding(dp(16), dp(24), dp(16), dp(24));
        FrameLayout marco = new FrameLayout(this);
        marco.addView(lv, new FrameLayout.LayoutParams(-1, -1));
        marco.addView(vacio, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
        lv.setEmptyView(vacio);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, 0, 1);
        mp.setMargins(dp(4), dp(4), dp(4), 0);
        p.addView(marco, mp);
        return p;
    }

    void abrirArchivos() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"video/*", "audio/*", "application/octet-stream"});
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        try { startActivityForResult(i, PICK_FILES); } catch (Exception e) { toast("No hay explorador de archivos"); }
    }

    void abrirCarpeta() {
        try { startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), PICK_FOLDER); }
        catch (Exception e) { toast("Este Android no permite elegir carpetas; usa «Abrir archivos»"); }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null) return;
        List<Uri> uris = new ArrayList<>();
        if (req == PICK_FILES) {
            if (data.getClipData() != null) {
                for (int i = 0; i < data.getClipData().getItemCount(); i++) uris.add(data.getClipData().getItemAt(i).getUri());
            } else if (data.getData() != null) uris.add(data.getData());
            for (Uri u : uris) permiso(u);
            anadir(uris, lista.isEmpty());
        } else if (req == PICK_FOLDER && data.getData() != null) {
            Uri arbol = data.getData();
            permiso(arbol);
            red.execute(() -> {
                List<Uri> hijos = listarCarpeta(arbol);
                ui.post(() -> {
                    if (hijos.isEmpty()) toast("No hay música ni vídeos en esa carpeta");
                    else anadir(hijos, true);
                });
            });
        }
    }

    void permiso(Uri u) {
        try { getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
        catch (Exception ignored) { }
    }

    List<Uri> listarCarpeta(Uri arbol) {
        List<Uri> out = new ArrayList<>();
        List<String[]> encontrados = new ArrayList<>();
        try {
            String raiz = DocumentsContract.getTreeDocumentId(arbol);
            List<String> pendientes = new ArrayList<>();
            pendientes.add(raiz);
            ContentResolver cr = getContentResolver();
            int nivel = 0;
            while (!pendientes.isEmpty() && nivel < 4) {
                List<String> sig = new ArrayList<>();
                for (String id : pendientes) {
                    Uri hijos = DocumentsContract.buildChildDocumentsUriUsingTree(arbol, id);
                    try (Cursor c = cr.query(hijos, new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                            DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE},
                            null, null, null)) {
                        while (c != null && c.moveToNext()) {
                            String did = c.getString(0), nom = c.getString(1), mime = c.getString(2);
                            if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) sig.add(did);
                            else if ((mime != null && (mime.startsWith("audio/") || mime.startsWith("video/"))) || esMedio(nom))
                                encontrados.add(new String[]{nom, did});
                        }
                    }
                }
                pendientes = sig;
                nivel++;
            }
            Collections.sort(encontrados, (a, b) -> a[0].compareToIgnoreCase(b[0]));
            for (String[] e : encontrados) out.add(DocumentsContract.buildDocumentUriUsingTree(arbol, e[1]));
        } catch (Exception ignored) { }
        return out;
    }

    static boolean esMedio(String n) {
        if (n == null) return false;
        String l = n.toLowerCase(Locale.ROOT);
        return l.matches(".*\\.(mkv|mp4|m4v|webm|mov|avi|ts|m2ts|mts|3gp|mp3|flac|m4a|aac|wav|ogg|opus|wma|mka|ac3|eac3)$");
    }

    static boolean esAudio(String n) {
        String l = n == null ? "" : n.toLowerCase(Locale.ROOT);
        return l.matches(".*\\.(mp3|flac|m4a|aac|wav|ogg|opus|wma|mka|ac3|eac3)$");
    }

    String nombreDe(Uri u) {
        String n = null;
        try (Cursor c = getContentResolver().query(u, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) n = c.getString(0);
        } catch (Exception ignored) { }
        if (n == null) n = u.getLastPathSegment();
        return n == null ? "Archivo" : n;
    }

    boolean modoRadio = false;

    boolean esLista() { return !modoRadio; }

    void anadir(List<Uri> uris, boolean reproducir) {
        int inicio = lista.size();
        for (Uri u : uris) lista.add(new Pista(nombreDe(u), u));
        if (uris.isEmpty()) return;
        recargarLista(reproducir ? inicio : -1);
        toast(uris.size() == 1 ? "1 archivo añadido" : uris.size() + " archivos añadidos");
    }

    void recargarLista(int tocar) {
        if (ctl == null) { adLista.notifyDataSetChanged(); return; }
        if (modoRadio && tocar < 0) { adLista.notifyDataSetChanged(); return; }
        long pos = ctl.getCurrentPosition();
        int actual = ctl.getCurrentMediaItemIndex();
        List<MediaItem> items = new ArrayList<>();
        for (Pista p : lista) {
            items.add(new MediaItem.Builder().setUri(p.uri).setMediaId(p.uri.toString())
                    .setMediaMetadata(new MediaMetadata.Builder().setTitle(p.titulo).setArtist("LOR76 Media Center").build()).build());
        }
        if (tocar >= 0) {
            modoRadio = false;
            ctl.setMediaItems(items, tocar, 0);
            ctl.prepare();
            ctl.play();
        } else if (!items.isEmpty()) {
            ctl.setMediaItems(items, Math.min(Math.max(0, actual), items.size() - 1), pos);
            ctl.prepare();
        } else {
            ctl.stop();
            ctl.clearMediaItems();
        }
        adLista.notifyDataSetChanged();
    }

    void tocarLista(int i) {
        if (ctl == null) return;
        if (modoRadio) { recargarLista(i); return; }
        ctl.seekTo(i, 0);
        ctl.prepare();
        ctl.play();
        adLista.notifyDataSetChanged();
    }

    void vaciar() {
        lista.clear();
        if (!modoRadio && ctl != null) { ctl.stop(); ctl.clearMediaItems(); }
        adLista.notifyDataSetChanged();
    }

    void refrescarEstado() {
        if (ctl == null) return;
        MediaItem m = ctl.getCurrentMediaItem();
        String t = m != null && m.mediaMetadata.title != null ? m.mediaMetadata.title.toString() : "";
        estado.setText(modoRadio ? (t.isEmpty() ? "" : "● EN DIRECTO · " + t) : t);
        boolean vacio = ctl.getMediaItemCount() == 0;
        bienvenida.setVisibility(vacio ? View.VISIBLE : View.GONE);
        bPlay.icono = ctl.isPlaying() ? "pause" : "play";
        bPlay.invalidate();
        adLista.notifyDataSetChanged();
        if (adRadio != null) adRadio.notifyDataSetChanged();
    }

    // ---------------------------------------------------------------- Radio
    View crearRadio() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(8), 0, dp(8), dp(8));
        EditText buscar = new EditText(this);
        buscar.setHint("Buscar cualquier emisora española…");
        buscar.setSingleLine(true);
        buscar.setTextColor(0xFF0F2B0C);
        buscar.setHintTextColor(0xFF6D757C);
        GradientDrawable f = new GradientDrawable();
        f.setColor(0xFFE9ECEF);
        f.setCornerRadius(dp(8));
        buscar.setBackground(f);
        buscar.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
        bp.setMargins(dp(4), dp(4), dp(4), dp(6));
        p.addView(buscar, bp);
        GridView g = new GridView(this);
        g.setNumColumns(GridView.AUTO_FIT);
        g.setColumnWidth(dp(104));
        g.setVerticalSpacing(dp(8));
        g.setHorizontalSpacing(dp(8));
        g.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        adRadio = new AdaptadorTarjetas(emisoras, true);
        g.setAdapter(adRadio);
        g.setOnItemClickListener((a, v, i, id) -> tocarRadio(emisoras.get(i)));
        p.addView(g, new LinearLayout.LayoutParams(-1, 0, 1));
        buscar.addTextChangedListener(new TextWatcher() {
            Runnable r;
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable s) {
                if (r != null) ui.removeCallbacks(r);
                String q = s.toString().trim();
                r = () -> buscarRadios(q);
                ui.postDelayed(r, 500);
            }
        });
        return p;
    }

    boolean radiosCargadas = false;

    void cargarRadios() {
        if (radiosCargadas) return;
        radiosCargadas = true;
        for (Tarjeta t : new ArrayList<>(emisoras)) red.execute(() -> resolver(t));
    }

    void buscarRadios(String q) {
        if (q.isEmpty()) {
            emisoras.clear();
            for (String[] e : EMISORAS) emisoras.add(new Tarjeta(e[0], e[1], e[2], e[3]));
            radiosCargadas = false;
            adRadio.notifyDataSetChanged();
            cargarRadios();
            return;
        }
        red.execute(() -> {
            try {
                JSONArray res = api("/json/stations/search?countrycode=ES&hidebroken=true&order=votes&reverse=true&limit=60&name="
                        + URLEncoder.encode(q, "UTF-8"));
                List<Tarjeta> nuevas = new ArrayList<>();
                List<String> vistos = new ArrayList<>();
                for (int i = 0; i < res.length(); i++) {
                    JSONObject o = res.getJSONObject(i);
                    String n = o.optString("name").trim();
                    if (n.isEmpty() || vistos.contains(n.toLowerCase(Locale.ROOT))) continue;
                    vistos.add(n.toLowerCase(Locale.ROOT));
                    Tarjeta t = new Tarjeta(n, n, n.length() > 4 ? n.substring(0, 4) : n, "#2fae28");
                    t.url = o.optString("url_resolved", o.optString("url"));
                    t.logo = o.optString("favicon");
                    t.detalle = detalle(o);
                    nuevas.add(t);
                }
                ui.post(() -> {
                    emisoras.clear();
                    emisoras.addAll(nuevas);
                    adRadio.notifyDataSetChanged();
                    for (Tarjeta t : nuevas) red.execute(() -> cargarLogo(t));
                });
            } catch (Exception e) {
                ui.post(() -> toast("Sin conexión con el directorio de radios"));
            }
        });
    }

    static String detalle(JSONObject o) {
        String c = o.optString("codec");
        int k = o.optInt("bitrate");
        return (c.isEmpty() ? "" : c) + (k > 0 ? " " + k + " kbps" : "");
    }

    JSONArray api(String ruta) throws Exception {
        Exception ultimo = null;
        for (String s : SERVIDORES) {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(s + ruta).openConnection();
                c.setConnectTimeout(8000);
                c.setReadTimeout(12000);
                c.setRequestProperty("User-Agent", "LOR76MediaCenter/1.0");
                try (InputStream in = c.getInputStream();
                     BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"))) {
                    StringBuilder sb = new StringBuilder();
                    String l;
                    while ((l = r.readLine()) != null) sb.append(l);
                    return new JSONArray(sb.toString());
                }
            } catch (Exception e) { ultimo = e; }
        }
        throw ultimo != null ? ultimo : new Exception("sin servidores");
    }

    /** Busca la emisión vigente y el logo de una emisora (prioriza la más votada y no HLS). */
    void resolver(Tarjeta t) {
        try {
            JSONArray res = api("/json/stations/search?countrycode=ES&hidebroken=true&order=votes&reverse=true&limit=12&name="
                    + URLEncoder.encode(t.busca, "UTF-8"));
            JSONObject mejor = null;
            for (int i = 0; i < res.length(); i++) {
                JSONObject o = res.getJSONObject(i);
                String u = o.optString("url_resolved", o.optString("url"));
                if (u.isEmpty()) continue;
                if (mejor == null) mejor = o;
                if (o.optString("name").toLowerCase(Locale.ROOT).contains(t.busca.toLowerCase(Locale.ROOT))) { mejor = o; break; }
            }
            if (mejor != null) {
                t.url = mejor.optString("url_resolved", mejor.optString("url"));
                t.logo = mejor.optString("favicon");
                t.detalle = detalle(mejor);
                cargarLogo(t);
            }
        } catch (Exception ignored) { }
    }

    void cargarLogo(Tarjeta t) {
        if (t.logo == null || t.logo.isEmpty()) return;
        Bitmap b = logos.get(t.logo);
        if (b == null) {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(t.logo).openConnection();
                c.setConnectTimeout(8000);
                c.setReadTimeout(10000);
                c.setInstanceFollowRedirects(true);
                c.setRequestProperty("User-Agent", "LOR76MediaCenter/1.0");
                try (InputStream in = c.getInputStream()) { b = BitmapFactory.decodeStream(in); }
                if (b != null && b.getWidth() >= 24) logos.put(t.logo, b); else b = null;
            } catch (Exception ignored) { b = null; }
        }
        if (b != null) {
            Bitmap fin = b;
            ui.post(() -> { t.bmp = fin; if (adRadio != null) adRadio.notifyDataSetChanged(); if (adStream != null) adStream.notifyDataSetChanged(); });
        }
    }

    Tarjeta sonando;

    void tocarRadio(Tarjeta t) {
        if (ctl == null) return;
        if (t.url == null) {
            estado.setText("Conectando con " + t.nombre + "…");
            red.execute(() -> {
                resolver(t);
                ui.post(() -> {
                    if (t.url == null) toast("No se encontró la emisión de " + t.nombre + " (¿hay internet?)");
                    else tocarRadio(t);
                });
            });
            return;
        }
        modoRadio = true;
        sonando = t;
        MediaMetadata.Builder md = new MediaMetadata.Builder().setTitle(t.nombre)
                .setArtist("Radio · EN DIRECTO" + (t.detalle != null && !t.detalle.isEmpty() ? " · " + t.detalle : ""));
        if (t.logo != null && !t.logo.isEmpty()) md.setArtworkUri(Uri.parse(t.logo));
        MediaItem item = new MediaItem.Builder().setUri(t.url).setMediaMetadata(md.build()).build();
        ctl.setMediaItem(item);
        ctl.prepare();
        ctl.play();
        refrescarEstado();
    }

    // ---------------------------------------------------------------- Streaming
    View crearStreaming() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(8), 0, dp(8), dp(8));
        LinearLayout fila = new LinearLayout(this);
        fila.addView(pill("▶ Reproducir enlace", v -> pedirEnlace()), lp(0, -2, 1));
        fila.addView(pill("⬇ Descargar vídeo", v -> abrirDescargador(null)), lp(0, -2, 1));
        p.addView(fila);
        TextView t = new TextView(this);
        t.setText("Se abren en su app o en el navegador");
        t.setTextColor(GRIS);
        t.setPadding(dp(6), dp(4), dp(6), dp(8));
        p.addView(t);
        GridView g = new GridView(this);
        g.setNumColumns(GridView.AUTO_FIT);
        g.setColumnWidth(dp(104));
        g.setVerticalSpacing(dp(8));
        g.setHorizontalSpacing(dp(8));
        g.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        adStream = new AdaptadorTarjetas(servicios, false);
        g.setAdapter(adStream);
        g.setOnItemClickListener((a, v, i, id) -> {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(servicios.get(i).url))); }
            catch (Exception e) { toast("No hay navegador para abrirlo"); }
        });
        p.addView(g, new LinearLayout.LayoutParams(-1, 0, 1));
        for (Tarjeta s : servicios) {
            s.logo = "https://www.google.com/s2/favicons?sz=128&domain=" + Uri.parse(s.url).getHost();
            red.execute(() -> cargarLogo(s));
        }
        return p;
    }

    /** Tarjeta con logo (o siglas de color mientras carga) y nombre. */
    class AdaptadorTarjetas extends BaseAdapter {
        final List<Tarjeta> datos;
        final boolean radio;
        AdaptadorTarjetas(List<Tarjeta> d, boolean r) { datos = d; radio = r; }
        public int getCount() { return datos.size(); }
        public Object getItem(int i) { return datos.get(i); }
        public long getItemId(int i) { return i; }
        public View getView(int i, View v, ViewGroup g) {
            LinearLayout c;
            if (v instanceof LinearLayout) c = (LinearLayout) v;
            else {
                c = new LinearLayout(MainActivity.this);
                c.setOrientation(LinearLayout.VERTICAL);
                c.setGravity(Gravity.CENTER_HORIZONTAL);
                c.setPadding(dp(6), dp(10), dp(6), dp(10));
                FrameLayout caja = new FrameLayout(MainActivity.this);
                ImageView im = new ImageView(MainActivity.this);
                im.setScaleType(ImageView.ScaleType.FIT_CENTER);
                TextView sig = new TextView(MainActivity.this);
                sig.setGravity(Gravity.CENTER);
                sig.setTextColor(Color.WHITE);
                sig.setTypeface(Typeface.DEFAULT_BOLD);
                sig.setTextSize(16);
                caja.addView(sig, new FrameLayout.LayoutParams(-1, -1));
                caja.addView(im, new FrameLayout.LayoutParams(-1, -1));
                c.addView(caja, new LinearLayout.LayoutParams(dp(68), dp(68)));
                TextView nom = new TextView(MainActivity.this);
                nom.setTextColor(TXT);
                nom.setTextSize(12);
                nom.setGravity(Gravity.CENTER);
                nom.setMaxLines(2);
                nom.setPadding(0, dp(6), 0, 0);
                c.addView(nom);
            }
            Tarjeta t = datos.get(i);
            FrameLayout caja = (FrameLayout) c.getChildAt(0);
            TextView sig = (TextView) caja.getChildAt(0);
            ImageView im = (ImageView) caja.getChildAt(1);
            TextView nom = (TextView) c.getChildAt(1);
            GradientDrawable fc = new GradientDrawable();
            fc.setCornerRadius(dp(12));
            if (t.bmp != null) {
                fc.setColor(Color.WHITE);
                im.setImageBitmap(t.bmp);
                im.setPadding(dp(6), dp(6), dp(6), dp(6));
                sig.setText("");
            } else {
                int col;
                try { col = Color.parseColor(t.color); } catch (Exception e) { col = 0xFF2FAE28; }
                fc.setColor(col);
                im.setImageDrawable(null);
                sig.setText(t.siglas);
            }
            caja.setBackground(fc);
            nom.setText(t.nombre);
            boolean act = radio && modoRadio && sonando == t;
            GradientDrawable fondo = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xEB2C3034, 0xF0101214});
            fondo.setCornerRadius(dp(12));
            fondo.setStroke(dp(act ? 2 : 1), act ? VERDE_F : 0xFF4A5056);
            c.setBackground(fondo);
            return c;
        }
    }

    // ---------------------------------------------------------------- botonera LOR76 (siempre visible)
    /** Botón redondo dibujado: gris oscuro con el símbolo verde (Play grande en verde). */
    class Boton extends View {
        String icono;
        final boolean grande;
        Boton(String ic, boolean g, View.OnClickListener l) {
            super(MainActivity.this);
            icono = ic; grande = g;
            setOnClickListener(l);
            setClickable(true);
        }
        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), r = Math.min(w, h) / 2f - dp(2), cx = w / 2f, cy = h / 2f;
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            if (grande) {
                p.setShader(new LinearGradient(0, cy - r, 0, cy + r, new int[]{0xFF8CF285, 0xFF3CB836, 0xFF1A6E16}, null, Shader.TileMode.CLAMP));
            } else {
                p.setShader(new LinearGradient(0, cy - r, 0, cy + r, new int[]{0xFF4B5157, 0xFF2C3034, 0xFF1C1F22}, null, Shader.TileMode.CLAMP));
            }
            if (isPressed()) p.setShader(new RadialGradient(cx, cy, r, 0xFF6CFF52, 0xFF1C1F22, Shader.TileMode.CLAMP));
            c.drawCircle(cx, cy, r, p);
            Paint borde = new Paint(Paint.ANTI_ALIAS_FLAG);
            borde.setStyle(Paint.Style.STROKE);
            borde.setStrokeWidth(dp(grande ? 2 : 1));
            borde.setColor(grande || isPressed() ? VERDE_F : BORDE);
            c.drawCircle(cx, cy, r, borde);
            Paint g = new Paint(Paint.ANTI_ALIAS_FLAG);
            g.setColor(grande ? Color.WHITE : VERDE);
            float s = r * 0.42f;
            Path pa = new Path();
            switch (icono) {
                case "play": pa.moveTo(cx - s * 0.6f, cy - s); pa.lineTo(cx - s * 0.6f, cy + s); pa.lineTo(cx + s, cy); pa.close(); break;
                case "pause": c.drawRect(cx - s * 0.75f, cy - s, cx - s * 0.2f, cy + s, g); c.drawRect(cx + s * 0.2f, cy - s, cx + s * 0.75f, cy + s, g); break;
                case "stop": c.drawRect(cx - s * 0.75f, cy - s * 0.75f, cx + s * 0.75f, cy + s * 0.75f, g); break;
                case "prev": c.drawRect(cx - s, cy - s, cx - s * 0.7f, cy + s, g); pa.moveTo(cx + s, cy - s); pa.lineTo(cx + s, cy + s); pa.lineTo(cx - s * 0.6f, cy); pa.close(); break;
                case "next": c.drawRect(cx + s * 0.7f, cy - s, cx + s, cy + s, g); pa.moveTo(cx - s, cy - s); pa.lineTo(cx - s, cy + s); pa.lineTo(cx + s * 0.6f, cy); pa.close(); break;
                case "rew": pa.moveTo(cx, cy - s); pa.lineTo(cx, cy + s); pa.lineTo(cx - s, cy); pa.close(); pa.moveTo(cx + s, cy - s); pa.lineTo(cx + s, cy + s); pa.lineTo(cx, cy); pa.close(); break;
                case "fwd": pa.moveTo(cx - s, cy - s); pa.lineTo(cx - s, cy + s); pa.lineTo(cx, cy); pa.close(); pa.moveTo(cx, cy - s); pa.lineTo(cx, cy + s); pa.lineTo(cx + s, cy); pa.close(); break;
                case "full": {
                    Paint l = new Paint(Paint.ANTI_ALIAS_FLAG); l.setColor(VERDE); l.setStrokeWidth(dp(2)); l.setStyle(Paint.Style.STROKE);
                    float a = s, b = s * 0.45f;
                    c.drawLine(cx - a, cy - a, cx - a + b, cy - a, l); c.drawLine(cx - a, cy - a, cx - a, cy - a + b, l);
                    c.drawLine(cx + a, cy - a, cx + a - b, cy - a, l); c.drawLine(cx + a, cy - a, cx + a, cy - a + b, l);
                    c.drawLine(cx - a, cy + a, cx - a + b, cy + a, l); c.drawLine(cx - a, cy + a, cx - a, cy + a - b, l);
                    c.drawLine(cx + a, cy + a, cx + a - b, cy + a, l); c.drawLine(cx + a, cy + a, cx + a, cy + a - b, l);
                    break;
                }
            }
            c.drawPath(pa, g);
        }
        @Override
        protected void drawableStateChanged() { super.drawableStateChanged(); invalidate(); }
    }

    String fmt(long ms) {
        if (ms < 0) ms = 0;
        long s = ms / 1000;
        return String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);
    }

    LinearLayout crearBarra() {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.VERTICAL);
        b.setPadding(dp(10), dp(6), dp(10), dp(6));
        GradientDrawable f = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xEB2C3034, 0xF0101214});
        f.setCornerRadius(dp(12));
        f.setStroke(dp(1), 0xFF4A5056);
        b.setBackground(f);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
        bp.setMargins(dp(6), dp(6), dp(6), 0);
        b.setLayoutParams(bp);

        LinearLayout t = new LinearLayout(this);
        t.setGravity(Gravity.CENTER_VERTICAL);
        tAct = new TextView(this); tAct.setTextColor(VERDE); tAct.setTextSize(13); tAct.setText("0:00:00");
        tTot = new TextView(this); tTot.setTextColor(VERDE); tTot.setTextSize(13); tTot.setText("0:00:00");
        barraTiempo = new SeekBar(this);
        barraTiempo.setMax(1000);
        if (Build.VERSION.SDK_INT >= 21) {
            barraTiempo.setProgressTintList(android.content.res.ColorStateList.valueOf(VERDE_F));
            barraTiempo.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFFC9CED3));
        }
        barraTiempo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean user) {
                if (user && ctl != null && ctl.getDuration() > 0) tAct.setText(fmt(ctl.getDuration() * v / 1000));
            }
            public void onStartTrackingTouch(SeekBar s) { arrastrando = true; }
            public void onStopTrackingTouch(SeekBar s) {
                arrastrando = false;
                if (ctl != null && ctl.getDuration() > 0) ctl.seekTo(ctl.getDuration() * s.getProgress() / 1000);
            }
        });
        t.addView(tAct);
        t.addView(barraTiempo, new LinearLayout.LayoutParams(0, -2, 1));
        t.addView(tTot);
        b.addView(t);

        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER);
        int n = dp(44), g = dp(56);
        r.addView(new Boton("stop", false, v -> { if (ctl != null) { ctl.stop(); ctl.clearMediaItems(); modoRadio = false; enlaceActual = null; refrescarEstado(); } }), cuad(n));
        r.addView(new Boton("prev", false, v -> { if (ctl != null) ctl.seekToPrevious(); }), cuad(n));
        r.addView(new Boton("rew", false, v -> { if (ctl != null) ctl.seekTo(Math.max(0, ctl.getCurrentPosition() - 10000)); }), cuad(n));
        bPlay = new Boton("play", true, v -> playPausa());
        r.addView(bPlay, cuad(g));
        r.addView(new Boton("fwd", false, v -> { if (ctl != null) ctl.seekTo(ctl.getCurrentPosition() + 10000); }), cuad(n));
        r.addView(new Boton("next", false, v -> { if (ctl != null) ctl.seekToNext(); }), cuad(n));
        r.addView(new Boton("full", false, v -> ponerPantallaCompleta(true)), cuad(n));
        b.addView(r);

        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout pills = new LinearLayout(this);
        pills.setGravity(Gravity.CENTER);
        pills.addView(pill("Audio ▾", v -> pistas(C.TRACK_TYPE_AUDIO, "Pista de audio")));
        pills.addView(pill("Subtítulos ▾", v -> pistas(C.TRACK_TYPE_TEXT, "Subtítulos")));
        pills.addView(pill("Velocidad ▾", v -> velocidad()));
        bRepetir = pill("Repetir: no", v -> repetir());
        pills.addView(bRepetir);
        bDescargar = pill("⬇ Descargar", v -> abrirDescargador(enlaceActual));
        pills.addView(bDescargar);
        for (int i = 0; i < pills.getChildCount(); i++) {
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(-2, -2);
            q.setMargins(dp(3), dp(2), dp(3), dp(2));
            pills.getChildAt(i).setLayoutParams(q);
        }
        hs.addView(pills);
        b.addView(hs, new LinearLayout.LayoutParams(-1, -2));
        return b;
    }

    LinearLayout.LayoutParams cuad(int s) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(s, s);
        p.setMargins(dp(3), dp(2), dp(3), dp(2));
        return p;
    }

    void pintarTiempo() {
        if (ctl == null) return;
        long d = ctl.getDuration(), pos = ctl.getCurrentPosition();
        boolean vivo = modoRadio || ctl.isCurrentMediaItemLive() || d == C.TIME_UNSET;
        if (!arrastrando) {
            tAct.setText(fmt(pos));
            tTot.setText(vivo && ctl.getMediaItemCount() > 0 ? "DIRECTO" : fmt(d == C.TIME_UNSET ? 0 : d));
            barraTiempo.setProgress(vivo ? (ctl.getMediaItemCount() > 0 ? 1000 : 0) : (d > 0 ? (int) (pos * 1000 / d) : 0));
        }
    }

    void playPausa() {
        if (ctl == null) return;
        if (ctl.getMediaItemCount() == 0) { mostrar(0); abrirArchivos(); return; }
        if (ctl.isPlaying()) ctl.pause(); else { if (ctl.getPlaybackState() == Player.STATE_IDLE) ctl.prepare(); ctl.play(); }
    }

    void pistas(int tipo, String titulo) {
        if (ctl == null || ctl.getMediaItemCount() == 0) { toast("Reproduce algo primero"); return; }
        try {
            new TrackSelectionDialogBuilder(this, titulo, ctl, tipo)
                    .setTheme(android.R.style.Theme_Material_Dialog_Alert)
                    .setShowDisableOption(tipo == C.TRACK_TYPE_TEXT)
                    .build().show();
        } catch (Exception e) { toast("Este archivo no tiene pistas para elegir"); }
    }

    void velocidad() {
        if (ctl == null) return;
        final float[] v = {0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f};
        String[] n = {"0,5x", "0,75x", "1x (normal)", "1,25x", "1,5x", "2x"};
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Velocidad")
                .setItems(n, (d, i) -> ctl.setPlaybackSpeed(v[i])).show();
    }

    void repetir() {
        if (ctl == null) return;
        int m = ctl.getRepeatMode();
        int sig = m == Player.REPEAT_MODE_OFF ? Player.REPEAT_MODE_ONE : m == Player.REPEAT_MODE_ONE ? Player.REPEAT_MODE_ALL : Player.REPEAT_MODE_OFF;
        ctl.setRepeatMode(sig);
        bRepetir.setText(sig == Player.REPEAT_MODE_OFF ? "Repetir: no" : sig == Player.REPEAT_MODE_ONE ? "Repetir: una" : "Repetir: todas");
    }

    LinearLayout crearBienvenida() {
        LinearLayout w = new LinearLayout(this);
        w.setOrientation(LinearLayout.VERTICAL);
        w.setGravity(Gravity.CENTER);
        w.setBackground(rayado());
        w.setClickable(true);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo_grande);
        w.addView(logo, new LinearLayout.LayoutParams(dp(84), dp(84)));
        TextView t = new TextView(this);
        t.setText("Vídeo · Música · Radio · Streaming");
        t.setTextColor(VERDE);
        t.setTextSize(15);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(8), 0, dp(8));
        w.addView(t);
        LinearLayout f = new LinearLayout(this);
        f.setGravity(Gravity.CENTER);
        f.addView(pill("Abrir archivos", v -> { mostrar(0); abrirArchivos(); }));
        f.addView(pill("📻 Radio", v -> mostrar(1)));
        f.addView(pill("▶ Enlace", v -> pedirEnlace()));
        for (int i = 0; i < f.getChildCount(); i++) {
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(-2, -2);
            q.setMargins(dp(4), 0, dp(4), 0);
            f.getChildAt(i).setLayoutParams(q);
        }
        w.addView(f);
        return w;
    }

    // ---------------------------------------------------------------- enlaces: reproducir y descargar
    static String extraerEnlace(String t) {
        if (t == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("https?://\\S+").matcher(t);
        return m.find() ? m.group() : null;
    }

    String portapapeles() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence c = cm.getPrimaryClip().getItemAt(0).getText();
                return extraerEnlace(c == null ? null : c.toString());
            }
        } catch (Exception ignored) { }
        return null;
    }

    EditText campoEnlace(String inicial) {
        EditText e = new EditText(this);
        e.setHint("https://… (YouTube, Vimeo, Twitch…)");
        e.setSingleLine(true);
        e.setTextColor(0xFF0F2B0C);
        e.setHintTextColor(0xFF6D757C);
        GradientDrawable f = new GradientDrawable();
        f.setColor(0xFFE9ECEF);
        f.setCornerRadius(dp(8));
        e.setBackground(f);
        e.setPadding(dp(12), dp(10), dp(12), dp(10));
        if (inicial != null) e.setText(inicial);
        return e;
    }

    void pedirEnlace() {
        EditText e = campoEnlace(portapapeles());
        LinearLayout c = new LinearLayout(this);
        c.setPadding(dp(18), dp(8), dp(18), 0);
        c.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("Reproducir enlace")
                .setView(c)
                .setPositiveButton("Reproducir", (d, w) -> reproducirEnlace(e.getText().toString().trim()))
                .setNegativeButton("Cancelar", null).show();
    }

    void reproducirEnlace(String url) {
        if (url == null || !url.startsWith("http") || ctl == null) { toast("Escribe un enlace que empiece por http"); return; }
        estado.setText("Preparando el vídeo… (la primera vez tarda un poco)");
        bajadas.execute(() -> {
            String directo = null, tit = null;
            try { directo = Descargador.direccion(this, url); tit = Descargador.titulo(this, url); }
            catch (Throwable ignored) { }
            String d = directo == null ? url : directo, t = tit == null ? url : tit;
            ui.post(() -> {
                modoRadio = false;
                enlaceActual = url;
                MediaItem it = new MediaItem.Builder().setUri(d)
                        .setMediaMetadata(new MediaMetadata.Builder().setTitle(t).setArtist("Streaming").build()).build();
                ctl.setMediaItem(it);
                ctl.prepare();
                ctl.play();
                refrescarEstado();
            });
        });
    }

    boolean descargando = false;

    void abrirDescargador(String inicial) {
        if (inicial == null) inicial = portapapeles();
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(8), dp(18), dp(4));
        EditText e = campoEnlace(inicial);
        c.addView(e, new LinearLayout.LayoutParams(-1, -2));
        RadioGroup rg = new RadioGroup(this);
        String[] f = {"Vídeo · mejor calidad (MKV)", "Vídeo · hasta 1080p (MP4)", "Vídeo · hasta 720p (MP4)",
                "Solo audio · MP3", "Solo audio · calidad original"};
        for (int i = 0; i < f.length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(f[i]);
            rb.setId(100 + i);
            rb.setTextColor(TXT);
            rg.addView(rb);
        }
        rg.check(100);
        c.addView(rg);
        CheckBox subs = new CheckBox(this);
        subs.setText("Incluir subtítulos en español");
        subs.setTextColor(TXT);
        c.addView(subs);
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100);
        if (Build.VERSION.SDK_INT >= 21) pb.setProgressTintList(android.content.res.ColorStateList.valueOf(VERDE_F));
        c.addView(pb, new LinearLayout.LayoutParams(-1, -2));
        TextView info = new TextView(this);
        info.setTextColor(GRIS);
        info.setText("Se guarda en Descargas › LOR76 Descargas");
        c.addView(info);
        AlertDialog dlg = new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("⬇ Descargador de vídeos")
                .setView(c)
                .setPositiveButton("Descargar", null)
                .setNegativeButton("Cerrar", null)
                .create();
        dlg.setOnShowListener(x -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String url = e.getText().toString().trim();
            if (!url.startsWith("http")) { info.setText("Pega un enlace que empiece por http"); return; }
            if (descargando) { info.setText("Ya hay una descarga en marcha"); return; }
            if (Build.VERSION.SDK_INT < 29 && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 8);
                info.setText("Acepta el permiso de almacenamiento y vuelve a pulsar Descargar");
                return;
            }
            int fmt = rg.getCheckedRadioButtonId() - 100;
            descargando = true;
            info.setText("Preparando el descargador… (la primera vez tarda un poco)");
            pb.setProgress(0);
            bajadas.execute(() -> {
                try {
                    List<String> hechos = Descargador.descargar(this, url, fmt, subs.isChecked(), (pct, linea) -> ui.post(() -> {
                        pb.setProgress((int) Math.max(0, Math.min(100, pct)));
                        info.setText(pct > 0 ? String.format(Locale.ROOT, "Descargando… %.0f %%", pct) : "Procesando…");
                    }));
                    ui.post(() -> {
                        descargando = false;
                        pb.setProgress(100);
                        info.setText(hechos.isEmpty() ? "No se guardó ningún archivo" : "Guardado en Descargas › LOR76 Descargas:\n" + hechos.get(0));
                        toast("Descarga terminada");
                    });
                } catch (Throwable err) {
                    ui.post(() -> {
                        descargando = false;
                        info.setText("No se pudo descargar: " + (err.getMessage() == null ? "error" : err.getMessage()));
                    });
                }
            });
        }));
        dlg.show();
    }

    // ---------------------------------------------------------------- pantalla completa
    void ponerPantallaCompleta(boolean full) {
        pantallaCompleta = full;
        cabecera.setVisibility(full ? View.GONE : View.VISIBLE);
        pestanas.setVisibility(full ? View.GONE : View.VISIBLE);
        contenido.setVisibility(full ? View.GONE : View.VISIBLE);
        estado.setVisibility(full ? View.GONE : View.VISIBLE);
        barra.setVisibility(full ? View.GONE : View.VISIBLE);
        pv.setUseController(full);
        if (full) pv.showController();
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) panelPlayer.getLayoutParams();
        p.height = full ? ViewGroup.LayoutParams.MATCH_PARENT : altoReproductor();
        p.weight = full ? 1 : 0;
        panelPlayer.setLayoutParams(p);
        View d = getWindow().getDecorView();
        if (full) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        } else {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        if (!pantallaCompleta) {
            LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) panelPlayer.getLayoutParams();
            p.height = altoReproductor();
            panelPlayer.setLayoutParams(p);
        }
    }

    @Override
    public void onBackPressed() {
        if (pantallaCompleta) { ponerPantallaCompleta(false); return; }
        super.onBackPressed();
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    @Override
    protected void onDestroy() {
        red.shutdownNow();
        ui.removeCallbacks(tic);
        super.onDestroy();
    }
}
