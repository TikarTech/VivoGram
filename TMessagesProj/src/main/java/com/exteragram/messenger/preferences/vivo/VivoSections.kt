/*

 VivoGram settings sections (AyuGram / CherryGram / NekoGram / Nagram).

 VivoGram is based on exteraGram: https://github.com/exteraSquad/exteraGram
 Licensed under the GNU GPL v. 3 or later.

*/

package com.exteragram.messenger.preferences.vivo

import android.view.View
import com.exteragram.messenger.config.BooleanPref
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

/** Stored switches. A switch only does something once the matching feature is wired in. */
object VivoConfig {
    // AyuGram
    var ayuGhostMode by BooleanPref(false)
    var ayuSaveDeletedMessages by BooleanPref(false)
    var ayuSaveEditHistory by BooleanPref(false)
    var ayuFilterAds by BooleanPref(false)
    var ayuEditedDeletedMarks by BooleanPref(true)
    var ayuSaveFromBannedChats by BooleanPref(false)
    var ayuTtlExpireButton by BooleanPref(false)

    // Nagram
    var nagramCombineMessage by BooleanPref(false)
    var nagramForcedCopy by BooleanPref(false)
    var nagramInvertReply by BooleanPref(false)
    var nagramUndoRedo by BooleanPref(false)
    var nagramScrollableChatPreview by BooleanPref(false)
    var nagramNoiseSuppression by BooleanPref(false)
}

class VivoFeature(
    val title: String,
    val get: () -> Boolean,
    val set: (Boolean) -> Unit,
)

abstract class VivoSectionActivity : BasePreferencesActivity() {

    protected abstract val sectionTitle: String
    protected abstract val sectionNote: String
    protected abstract val features: List<VivoFeature>

    override fun getTitle(): String = sectionTitle

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader(sectionTitle))
        features.forEachIndexed { index, feature ->
            items.add(uCheck(id = index + 1, text = feature.title, checked = feature.get(), searchable = false))
        }
        items.add(UItem.asShadow(sectionNote))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        val feature = features.getOrNull(item.id - 1) ?: return
        toggleBooleanSettingAndRefresh(item) { feature.set(it) }
    }
}

private const val NOTE_SUFFIX =
    "Переключатели сохраняются, но сами функции подключаются поэтапно. " +
        "VivoGram основан на exteraGram: https://github.com/exteraSquad/exteraGram"

class AyuPreferencesActivity : VivoSectionActivity() {
    override val sectionTitle = "AyuGram"
    override val sectionNote = "Функции по мотивам AyuGram (github.com/AyuGram/AyuGram4A). $NOTE_SUFFIX"
    override val features = listOf(
        VivoFeature("Режим призрака", { VivoConfig.ayuGhostMode }, { VivoConfig.ayuGhostMode = it }),
        VivoFeature("Сохранять удалённые сообщения", { VivoConfig.ayuSaveDeletedMessages }, { VivoConfig.ayuSaveDeletedMessages = it }),
        VivoFeature("Сохранять историю правок", { VivoConfig.ayuSaveEditHistory }, { VivoConfig.ayuSaveEditHistory = it }),
        VivoFeature("Фильтр рекламных сообщений", { VivoConfig.ayuFilterAds }, { VivoConfig.ayuFilterAds = it }),
        VivoFeature("Пометки «изменено» и «удалено»", { VivoConfig.ayuEditedDeletedMarks }, { VivoConfig.ayuEditedDeletedMarks = it }),
        VivoFeature("Сохранять чаты, где вас забанили", { VivoConfig.ayuSaveFromBannedChats }, { VivoConfig.ayuSaveFromBannedChats = it }),
        VivoFeature("Кнопка «истечь» для фото и видео с таймером", { VivoConfig.ayuTtlExpireButton }, { VivoConfig.ayuTtlExpireButton = it }),
    )
}

class CherryPreferencesActivity : VivoSectionActivity() {
    override val sectionTitle = "CherryGram"
    override val sectionNote = "Функции по мотивам CherryGram (github.com/arslan4k1390/Cherrygram) будут добавляться сюда. $NOTE_SUFFIX"
    override val features = emptyList<VivoFeature>()
}

class NekoPreferencesActivity : VivoSectionActivity() {
    override val sectionTitle = "NekoGram"
    override val sectionNote = "Функции по мотивам Nekogram (github.com/Nekogram/Nekogram) будут добавляться сюда. $NOTE_SUFFIX"
    override val features = emptyList<VivoFeature>()
}

class NagramPreferencesActivity : VivoSectionActivity() {
    override val sectionTitle = "Nagram"
    override val sectionNote = "Функции по мотивам Nagram (github.com/NextAlone/Nagram). $NOTE_SUFFIX"
    override val features = listOf(
        VivoFeature("Объединение сообщений", { VivoConfig.nagramCombineMessage }, { VivoConfig.nagramCombineMessage = it }),
        VivoFeature("Принудительное копирование", { VivoConfig.nagramForcedCopy }, { VivoConfig.nagramForcedCopy = it }),
        VivoFeature("Инвертировать ответ", { VivoConfig.nagramInvertReply }, { VivoConfig.nagramInvertReply = it }),
        VivoFeature("Отмена и повтор при вводе", { VivoConfig.nagramUndoRedo }, { VivoConfig.nagramUndoRedo = it }),
        VivoFeature("Прокручиваемый предпросмотр чата", { VivoConfig.nagramScrollableChatPreview }, { VivoConfig.nagramScrollableChatPreview = it }),
        VivoFeature("Шумоподавление голосовых", { VivoConfig.nagramNoiseSuppression }, { VivoConfig.nagramNoiseSuppression = it }),
    )
}
