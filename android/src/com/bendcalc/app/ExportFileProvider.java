package com.bendcalc.app;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

/**
 * Lightweight, dependency-free ContentProvider that safely exposes exported JPG/ZIP
 * files and temporary camera photos stored inside getCacheDir() to Android's Share Sheet
 * and Camera apps via content://com.bendcalc.app.exportprovider/{exports|camera}/{filename}.
 */
public class ExportFileProvider extends ContentProvider {
    public static final String AUTHORITY = "com.bendcalc.app.exportprovider";

    @Override
    public boolean onCreate() {
        return true;
    }

    private File resolveSafeFile(Uri uri) throws FileNotFoundException {
        if (getContext() == null) throw new FileNotFoundException("No context");
        List<String> segs = uri.getPathSegments();
        if (segs == null || segs.size() != 2) {
            throw new FileNotFoundException("Invalid URI path");
        }
        String dirName = segs.get(0);
        String fileName = segs.get(1);
        if (!"exports".equals(dirName) && !"camera".equals(dirName)) {
            throw new FileNotFoundException("Forbidden folder");
        }
        if (fileName.contains("/") || fileName.contains("\\") || fileName.contains("..")) {
            throw new FileNotFoundException("Invalid file name");
        }
        File baseDir = new File(getContext().getCacheDir(), dirName);
        File target = new File(baseDir, fileName);
        try {
            String baseCanon = baseDir.getCanonicalPath();
            String targetCanon = target.getCanonicalPath();
            if (!targetCanon.startsWith(baseCanon + File.separator)) {
                throw new FileNotFoundException("Path outside allowed directory");
            }
        } catch (IOException e) {
            throw new FileNotFoundException("Canonical resolution failed");
        }
        return target;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File f = resolveSafeFile(uri);
        int flags = ParcelFileDescriptor.MODE_READ_ONLY;
        if (mode != null && mode.contains("w")) {
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            flags = ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE;
        }
        return ParcelFileDescriptor.open(f, flags);
    }

    @Override
    public String getType(Uri uri) {
        String p = uri.getLastPathSegment();
        if (p == null) return "application/octet-stream";
        String lower = p.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".zip")) return "application/zip";
        if (lower.endsWith(".txt")) return "text/plain";
        return "application/octet-stream";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        try {
            File f = resolveSafeFile(uri);
            String[] cols = (projection != null && projection.length > 0)
                    ? projection
                    : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
            MatrixCursor cursor = new MatrixCursor(cols, 1);
            Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length; i++) {
                if (OpenableColumns.DISPLAY_NAME.equals(cols[i])) row[i] = f.getName();
                else if (OpenableColumns.SIZE.equals(cols[i])) row[i] = f.length();
            }
            cursor.addRow(row);
            return cursor;
        } catch (FileNotFoundException e) {
            return null;
        }
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) { return null; }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
}
