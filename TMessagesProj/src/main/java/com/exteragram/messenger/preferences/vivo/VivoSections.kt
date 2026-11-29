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

/** Only switches whose feature is really wired in live here. */
object VivoConfig {
    // AyuGram: ghost essentials (defaults = normal behaviour)
    var ayuSendReadPackets by BooleanPref(true)
    var ayuSendOnlinePackets by BooleanPref(true)
    var ayuSendUploadProgress by BooleanPref(true)

    fun isGhostMode(): Boolean = !ayuSendReadPackets && !ayuSendOnlinePackets && !ayuSendUploadProgress

    fun setGhostMode(enabled: Boolean) {
        ayuSendReadPackets = !enabled
        ayuSendOnlinePackets = !enabled
        ayuSendUploadProgress = !enabled
    }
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
    "VivoGram основан на exteraGram: https://github.com/exteraSquad/exteraGram"

class AyuPreferencesActivity : VivoSectionActivity() {
    override val sectionTitle = "AyuGram"
    override val sectionNote =
        "Режим призрака: не отправлять «прочитано», статус «онлайн» и «печатает». " +
            "Функции по мотивам AyuGram (github.com/AyuGram/AyuGram4A). Остальное добавляется по мере готовности. $NOTE_SUFFIX"
    override val features = listOf(
        VivoFeature("Режим призрака", { VivoConfig.isGhostMode() }, { VivoConfig.setGhostMode(it) }),
        VivoFeature("Отправлять «прочитано»", { VivoConfig.ayuSendReadPackets }, { VivoConfig.ayuSendReadPackets = it }),
        VivoFeature("Отправлять статус «онлайн»", { VivoConfig.ayuSendOnlinePackets }, { VivoConfig.ayuSendOnlinePackets = it }),
        VivoFeature("Отправлять «печатает» и прогресс загрузки", { VivoConfig.ayuSendUploadProgress }, { VivoConfig.ayuSendUploadProgress = it }),
    )
}

class CherryPreferencesActivity : VivoSectionActivity() {
    override val sectionTitle = "CherryGram"
    override val sectionNote = "Функции по мотивам CherryGram (github.com/arslan4k1390/Cherrygram) добавляются по мере готовности. $NOTE_SUFFIX"
    override val features = emptyList<VivoFeature>()
}

class NekoPreferencesActivity : VivoSectionActivity() {
    override val sectionTitle = "NekoGram"
    override val sectionNote = "Функции по мотивам Nekogram (github.com/Nekogram/Nekogram) добавляются по мере готовности. $NOTE_SUFFIX"
    override val features = emptyList<VivoFeature>()
}

class NagramPreferencesActivity : VivoSectionActivity() {
    override val sectionTitle = "Nagram"
    override val sectionNote = "Функции по мотивам Nagram (github.com/NextAlone/Nagram) добавляются по мере готовности. $NOTE_SUFFIX"
    override val features = emptyList<VivoFeature>()
}
