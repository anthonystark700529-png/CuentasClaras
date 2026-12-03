package com.lor76.mediacenter;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import com.yausername.ffmpeg.FFmpeg;
import com.yausername.youtubedl_android.YoutubeDL;
import com.yausername.youtubedl_android.YoutubeDLRequest;
import com.yausername.youtubedl_android.mapper.VideoInfo;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import kotlin.Unit;

/** yt-dlp dentro de la app: obtener la dirección de un vídeo y descargarlo a «Descargas/LOR76 Descargas». */
public class Descargador {

    public interface Progreso { void cambio(float porcentaje, String linea); }

    static boolean listo = false;
    static boolean actualizado = false;

    /** Prepara yt-dlp y ffmpeg (la primera vez tarda unos segundos). Llamar fuera del hilo principal. */
    public static synchronized void preparar(Context c) throws Exception {
        if (!listo) {
            YoutubeDL.getInstance().init(c);
            FFmpeg.getInstance().init(c);
            listo = true;
        }
        if (!actualizado) {
            actualizado = true;
            actualizar(c);
        }
    }

    /** Pone al día yt-dlp (YouTube cambia a menudo). Si falla, se sigue con la versión incluida. */
    static void actualizar(Context c) {
        try {
            Class<?> canal = Class.forName("com.yausername.youtubedl_android.YoutubeDL$UpdateChannel");
            Object estable = null;
            try { estable = canal.getField("_STABLE").get(null); } catch (Exception ignored) { }
            if (estable == null) {
                try {
                    Class<?> s = Class.forName("com.yausername.youtubedl_android.YoutubeDL$UpdateChannel$STABLE");
                    estable = s.getField("INSTANCE").get(null);
                } catch (Exception ignored) { }
            }
            if (estable != null) {
                Method m = YoutubeDL.class.getMethod("updateYoutubeDL", Context.class, canal);
                m.invoke(YoutubeDL.getInstance(), c, estable);
            }
        } catch (Throwable ignored) { }
    }

    /** Dirección directa para reproducir un enlace (YouTube y otras webs) dentro de la app. */
    public static String direccion(Context c, String url) throws Exception {
        preparar(c);
        YoutubeDLRequest r = new YoutubeDLRequest(url);
        r.addOption("-f", "b[height<=1080]/b");
        r.addOption("--no-playlist");
        VideoInfo info = YoutubeDL.getInstance().getInfo(r);
        return info.getUrl();
    }

    public static String titulo(Context c, String url) {
        try {
            preparar(c);
            YoutubeDLRequest r = new YoutubeDLRequest(url);
            r.addOption("--no-playlist");
            VideoInfo info = YoutubeDL.getInstance().getInfo(r);
            return info.getTitle();
        } catch (Exception e) {
            return null;
        }
    }

    /** formato: 0 mejor calidad · 1 hasta 1080p · 2 hasta 720p · 3 solo audio MP3 · 4 solo audio original */
    public static List<String> descargar(Context c, String url, int formato, boolean subs, Progreso p) throws Exception {
        preparar(c);
        File tmp = new File(c.getExternalFilesDir(null), "descargas_tmp");
        if (!tmp.exists()) tmp.mkdirs();
        for (File f : listar(tmp)) f.delete();
        YoutubeDLRequest r = new YoutubeDLRequest(url);
        r.addOption("--no-playlist");
        r.addOption("-o", tmp.getAbsolutePath() + "/%(title).150B.%(ext)s");
        switch (formato) {
            case 1: r.addOption("-f", "bv*[height<=1080]+ba/b[height<=1080]"); r.addOption("--merge-output-format", "mp4"); break;
            case 2: r.addOption("-f", "bv*[height<=720]+ba/b[height<=720]"); r.addOption("--merge-output-format", "mp4"); break;
            case 3: r.addOption("-f", "ba/b"); r.addOption("-x"); r.addOption("--audio-format", "mp3"); r.addOption("--audio-quality", "0"); break;
            case 4: r.addOption("-f", "ba/b"); r.addOption("-x"); break;
            default: r.addOption("-f", "bv*+ba/b"); r.addOption("--merge-output-format", "mkv"); break;
        }
        if (subs && formato < 3) {
            r.addOption("--write-subs");
            r.addOption("--sub-langs", "es.*,es");
            r.addOption("--embed-subs");
        }
        YoutubeDL.getInstance().execute(r, "lor76", (Float pct, Long eta, String linea) -> {
            if (p != null) p.cambio(pct == null ? 0f : pct, linea == null ? "" : linea);
            return Unit.INSTANCE;
        });
        List<String> guardados = new ArrayList<>();
        for (File f : listar(tmp)) {
            if (f.getName().endsWith(".part") || f.getName().endsWith(".ytdl")) continue;
            guardados.add(publicar(c, f));
            f.delete();
        }
        return guardados;
    }

    static List<File> listar(File d) {
        List<File> l = new ArrayList<>();
        File[] fs = d.listFiles();
        if (fs != null) for (File f : fs) if (f.isFile()) l.add(f);
        return l;
    }

    /** Copia el archivo terminado a la carpeta pública «Descargas/LOR76 Descargas». */
    static String publicar(Context c, File f) throws Exception {
        String nombre = f.getName();
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues v = new ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, nombre);
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/LOR76 Descargas");
            ContentResolver cr = c.getContentResolver();
            Uri u = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            if (u == null) throw new Exception("No se pudo guardar en Descargas");
            try (InputStream in = new FileInputStream(f); OutputStream out = cr.openOutputStream(u)) {
                copiar(in, out);
            }
        } else {
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "LOR76 Descargas");
            if (!dir.exists()) dir.mkdirs();
            try (InputStream in = new FileInputStream(f); OutputStream out = new FileOutputStream(new File(dir, nombre))) {
                copiar(in, out);
            }
        }
        return nombre;
    }

    static void copiar(InputStream in, OutputStream out) throws Exception {
        byte[] b = new byte[256 * 1024];
        int n;
        while ((n = in.read(b)) > 0) out.write(b, 0, n);
    }
}
