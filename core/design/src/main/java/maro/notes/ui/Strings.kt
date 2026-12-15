package maro.notes.ui

import androidx.compose.runtime.compositionLocalOf
import maro.notes.data.ParagraphStyle

enum class Lang { EN, AR }

class Strings(val lang: Lang) {
    private val ar: Boolean get() = lang == Lang.AR

    /** True when the interface is Arabic; also drives RTL and Arabic dates. */
    val isArabic: Boolean get() = ar

    val english: String get() = "English"
    val arabicName: String get() = "العربية"
    val languageSystem: String get() = if (ar) "النظام" else "System"

    val folders: String get() = if (ar) "المجلدات" else "Folders"
    val notes: String get() = if (ar) "النوتات" else "Notes"
    val search: String get() = if (ar) "بحث" else "Search"
    val newFolder: String get() = if (ar) "مجلد جديد" else "New Folder"
    val newNote: String get() = if (ar) "نوتة جديدة" else "New Note"
    val folderName: String get() = if (ar) "اسم المجلد" else "Folder Name"
    val cancel: String get() = if (ar) "إلغاء" else "Cancel"
    val save: String get() = if (ar) "حفظ" else "Save"
    val done: String get() = if (ar) "تم" else "Done"
    val delete: String get() = if (ar) "حذف" else "Delete"
    val rename: String get() = if (ar) "إعادة تسمية" else "Rename"
    val move: String get() = if (ar) "نقل" else "Move"
    val pin: String get() = if (ar) "تثبيت" else "Pin"
    val unpin: String get() = if (ar) "إلغاء التثبيت" else "Unpin"
    val pinned: String get() = if (ar) "مثبتة" else "Pinned"
    val settings: String get() = if (ar) "الإعدادات" else "Settings"
    val appearance: String get() = if (ar) "المظهر" else "Appearance"
    val theme: String get() = if (ar) "الثيم" else "Theme"
    val system: String get() = if (ar) "النظام" else "System"
    val light: String get() = if (ar) "فاتح" else "Light"
    val dark: String get() = if (ar) "غامق" else "Dark"
    val accentColor: String get() = if (ar) "اللون الأساسي" else "Accent Color"
    val language: String get() = if (ar) "اللغة" else "Language"
    val emptyNotes: String get() = if (ar) "لا توجد نوتات" else "No Notes"
    val emptyNotesHint: String get() = if (ar) "اضغط الزر لإنشاء نوتة جديدة" else "Tap the button to write your first note"
    val emptyFolders: String get() = if (ar) "لا توجد مجلدات" else "No Folders"
    val noResults: String get() = if (ar) "لا نتائج" else "No Results"
    val searchAll: String get() = if (ar) "بحث في كل النوتات" else "Search all notes"
    val tags: String get() = if (ar) "الوسوم" else "Tags"
    val exportPdf: String get() = if (ar) "تصدير PDF" else "Export PDF"
    val exportDocx: String get() = if (ar) "تصدير DOCX" else "Export DOCX"
    val exportFailed: String get() = if (ar) "التصدير فشل" else "Export failed"
    val security: String get() = if (ar) "الخصوصية" else "Privacy"
    val appLock: String get() = if (ar) "قفل التطبيق" else "Lock App"
    val appLockHint: String get() = if (ar) "يفتح التطبيق ببصمتك أو بوشك أو برقم سر الجهاز" else "Open the app with your fingerprint, face unlock or screen lock"
    val lockNote: String get() = if (ar) "قفل النوتة" else "Lock Note"
    val removeLock: String get() = if (ar) "إلغاء القفل" else "Remove Lock"
    val lockedNote: String get() = if (ar) "نوتة مقفولة" else "Locked Note"
    val lockedNoteHint: String get() = if (ar) "افتحها ببصمتك أو برقم سر الجهاز" else "Unlock with your fingerprint or screen lock"
    val unlock: String get() = if (ar) "فتح" else "Unlock"
    val appLocked: String get() = if (ar) "Maro Notes مقفول" else "Maro Notes is Locked"
    val biometricUnavailable: String get() = if (ar) "البصمة مش متاحة" else "Biometrics Unavailable"
    val biometricUnavailableHint: String get() = if (ar) "ضيف بصمة أو رقم سر للجهاز الأول من إعدادات النظام" else "Add a fingerprint, face or passcode in your device settings first"
    val wrongCredentials: String get() = if (ar) "مقدرناش نتأكد من هويتك" else "Could not verify it is you"
    val newSmartFolder: String get() = if (ar) "مجلد ذكي جديد" else "New Smart Folder"
    val smartFolders: String get() = if (ar) "مجلدات ذكية" else "Smart Folders"
    val smartFolderHint: String get() = if (ar) "يعرض النوتات اللي فيها الوسم ده" else "Shows notes that carry this tag"
    val tagName: String get() = if (ar) "الوسم (من غير #)" else "Tag (without #)"
    val onlyPinned: String get() = if (ar) "المثبتة فقط" else "Pinned only"
    val recentlyDeleted: String get() = if (ar) "المحذوفة حديثًا" else "Recently Deleted"
    val deleted: String get() = if (ar) "تم حذف النوتة" else "Note deleted"
    val undo: String get() = if (ar) "تراجع" else "Undo"
    val deletedFolder: String get() = if (ar) "تم حذف المجلد" else "Folder deleted"
    val noteCount: (Int) -> String = { n ->
        if (ar) (if (n == 0) "لا نوتات" else if (n == 1) "نوتة واحدة" else "$n نوتة")
        else if (n == 0) "No notes" else if (n == 1) "1 note" else "$n notes"
    }
    val format: String get() = if (ar) "تنسيق" else "Format"
    val styleTitle: String get() = if (ar) "عنوان" else "Title"
    val styleHeading: String get() = if (ar) "عنوان فرعي" else "Heading"
    val styleSubheading: String get() = if (ar) "عنوان أصغر" else "Subheading"
    val styleBody: String get() = if (ar) "نص" else "Body"
    val styleMono: String get() = if (ar) "مونو" else "Monostyled"
    val styleBullet: String get() = if (ar) "نقاط" else "Bulleted List"
    val styleDash: String get() = if (ar) "شرطات" else "Dashed List"
    val styleNumbered: String get() = if (ar) "مرقّم" else "Numbered List"
    val styleQuote: String get() = if (ar) "اقتباس" else "Block Quote"
    val styleChecklist: String get() = if (ar) "قائمة مهام" else "Checklist"
    val styleTable: String get() = if (ar) "جدول" else "Table"
    val styleImage: String get() = if (ar) "صورة" else "Image"
    val noteTitleHint: String get() = if (ar) "عنوان" else "Title"
    val noteBodyHint: String get() = if (ar) "ابدأ الكتابة" else "Start writing"
    val today: String get() = if (ar) "اليوم" else "Today"
    val yesterday: String get() = if (ar) "أمس" else "Yesterday"
    val justNow: String get() = if (ar) "الآن" else "Now"
    val about: String get() = if (ar) "عن التطبيق" else "About"
    val version: String get() = if (ar) "الإصدار" else "Version"
    val aboutText: String get() = if (ar) "نوتات محلية على جهازك. بدون حساب، وبدون مزامنة." else "Notes that stay on your device. No account, no sync."
    val deleteNote: String get() = if (ar) "حذف النوتة" else "Delete Note"
    val deleteFolder: String get() = if (ar) "حذف المجلد" else "Delete Folder"
    val deleteFolderMessage: String = if (ar) "ستنتقل كل النوتات داخل هذا المجلد إلى المحذوفة." else "All notes in this folder will move to Recently Deleted."
    val deleteForever: String get() = if (ar) "حذف نهائي" else "Delete Forever"
    val restore: String get() = if (ar) "استعادة" else "Restore"
    val emptyTrash: String get() = if (ar) "المحذوفة فارغة" else "Nothing deleted"
    val more: String get() = if (ar) "المزيد" else "More"
    val redo: String get() = if (ar) "إعادة" else "Redo"
    val share: String get() = if (ar) "مشاركة" else "Share"
    val checklist: String get() = if (ar) "قائمة مهام" else "Checklist"
    val attach: String get() = if (ar) "إرفاق ملف" else "Attach File"
    val diagnostics: String get() = if (ar) "التشخيص" else "Diagnostics"
    val lastCrash: String get() = if (ar) "آخر مشكلة" else "Last problem"
    val noCrash: String get() = if (ar) "مفيش مشاكل مسجّلة" else "No problems recorded"
    val deviceInfo: String get() = if (ar) "معلومات الجهاز" else "Device"

    fun styleName(style: ParagraphStyle): String = when (style) {
        ParagraphStyle.TITLE -> styleTitle
        ParagraphStyle.HEADING -> styleHeading
        ParagraphStyle.SUBHEADING -> styleSubheading
        ParagraphStyle.BODY -> styleBody
        ParagraphStyle.MONO -> styleMono
        ParagraphStyle.BULLET -> styleBullet
        ParagraphStyle.DASH -> styleDash
        ParagraphStyle.NUMBERED -> styleNumbered
        ParagraphStyle.QUOTE -> styleQuote
    }
}

val LocalStrings = compositionLocalOf { Strings(Lang.EN) }
