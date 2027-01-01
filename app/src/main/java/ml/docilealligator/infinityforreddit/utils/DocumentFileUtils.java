package ml.docilealligator.infinityforreddit.utils;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;

import androidx.annotation.NonNull;

import java.util.HashSet;
import java.util.Set;

public class DocumentFileUtils {
    /**
     * Returns the names of everything directly inside a tree directory using a single query.
     * DocumentFile.findFile() instead queries the name of each child separately on every call,
     * which is noticeably slow in a directory with many files.
     * Like findFile(), a failed query is treated as if nothing was found.
     */
    @NonNull
    public static Set<String> listFileNames(Context context, Uri directoryUri) {
        Set<String> fileNames = new HashSet<>();
        Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(directoryUri,
                DocumentsContract.getDocumentId(directoryUri));
        try (Cursor cursor = context.getContentResolver().query(childrenUri,
                new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME}, null, null, null)) {
            while (cursor != null && cursor.moveToNext()) {
                fileNames.add(cursor.getString(0));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return fileNames;
    }
}
