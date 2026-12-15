package maro.notes.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import maro.notes.MainActivity
import maro.notes.R
import maro.notes.data.Graph
import maro.notes.data.Note
import maro.notes.util.formatListDate

/**
 * Home-screen widget: the pinned notes first, then the newest ones. Locked
 * notes never appear here, and a tap opens the note itself.
 */
class MaroWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { update(context, manager, it) }
    }

    override fun onEnabled(context: Context) {
        refresh(context)
    }

    companion object {
        private const val MAX_ROWS = 5

        /** Redraws every placed widget, for example after a note changed. */
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, MaroWidgetProvider::class.java))
            ids.forEach { update(context, manager, it) }
        }

        fun update(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_maro)
            val notes = try {
                Graph.repo.data.value.notes
                    .filter { !it.trashed && !it.locked }
                    .sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.updatedAt })
                    .take(MAX_ROWS)
            } catch (_: Throwable) {
                emptyList()
            }

            views.removeAllViews(R.id.widget_list)
            if (notes.isEmpty()) {
                views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_empty, View.GONE)
                notes.forEach { note ->
                    val row = RemoteViews(context.packageName, R.layout.widget_row)
                    row.setTextViewText(R.id.row_title, note.title.ifBlank { "New Note" })
                    row.setTextViewText(R.id.row_meta, formatListDate(note.updatedAt))
                    row.setOnClickPendingIntent(R.id.row_root, noteIntent(context, note.id))
                    views.addView(R.id.widget_list, row)
                }
            }
            views.setOnClickPendingIntent(R.id.widget_header, openApp(context))
            manager.updateAppWidget(widgetId, views)
        }

        private fun noteIntent(context: Context, noteId: String): PendingIntent = PendingIntent.getActivity(
            context,
            noteId.hashCode(),
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_NOTE_ID, noteId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        private fun openApp(context: Context): PendingIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
