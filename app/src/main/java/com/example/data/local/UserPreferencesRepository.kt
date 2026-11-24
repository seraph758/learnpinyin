package com.example.data.local

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CatRewardsCatalog
import com.example.model.CustomRewardMeta
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pinyin_prefs")

@Immutable
data class UserPreferences(
    val slowSpeech: Boolean = true,
    val autoPronounce: Boolean = true,
    val toneChimeEnabled: Boolean = true,
    val catPuzzlePieces: Int = 0,
    val customRewards: List<CustomRewardMeta> = emptyList(),
    val rewardProgressMap: Map<String, Int> = emptyMap()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val SLOW_SPEECH = booleanPreferencesKey("slow_speech")
        val AUTO_PRONOUNCE = booleanPreferencesKey("auto_pronounce")
        val TONE_CHIME_ENABLED = booleanPreferencesKey("tone_chime_enabled")
        val CAT_PUZZLE_PIECES = intPreferencesKey("cat_puzzle_pieces")
        val CUSTOM_REWARDS_JSON = stringPreferencesKey("custom_rewards_json")
        val REWARD_PROGRESS_JSON = stringPreferencesKey("reward_progress_json")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val customList = parseCustomRewards(prefs[Keys.CUSTOM_REWARDS_JSON])
        val legacyPieces = (prefs[Keys.CAT_PUZZLE_PIECES] ?: 0).coerceIn(0, CatRewardsCatalog.totalPieces)
        val rawMap = parseProgressMap(prefs[Keys.REWARD_PROGRESS_JSON])
        val mergedCards = CatRewardsCatalog.mergeCards(customList)
        val normalizedMap = CatRewardsCatalog.normalizeProgressMap(mergedCards, rawMap, legacyPieces)

        UserPreferences(
            slowSpeech = prefs[Keys.SLOW_SPEECH] ?: true,
            autoPronounce = prefs[Keys.AUTO_PRONOUNCE] ?: true,
            toneChimeEnabled = prefs[Keys.TONE_CHIME_ENABLED] ?: true,
            catPuzzlePieces = CatRewardsCatalog.totalUnlockedPieces(mergedCards, normalizedMap),
            customRewards = customList,
            rewardProgressMap = normalizedMap
        )
    }

    suspend fun setSlowSpeech(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SLOW_SPEECH] = enabled }
    }

    suspend fun setAutoPronounce(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_PRONOUNCE] = enabled }
    }

    suspend fun setToneChimeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TONE_CHIME_ENABLED] = enabled }
    }

    suspend fun addCustomReward(meta: CustomRewardMeta) {
        addCustomRewards(listOf(meta))
    }

    suspend fun addCustomRewards(metas: List<CustomRewardMeta>) {
        if (metas.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = parseCustomRewards(prefs[Keys.CUSTOM_REWARDS_JSON]).toMutableList()
            // Newest custom rewards go first so children unlock them next
            current.addAll(0, metas)
            prefs[Keys.CUSTOM_REWARDS_JSON] = serializeCustomRewards(current)

            // Ensure existing built-in legacy progress is preserved in map before adding new cards
            val rawMap = parseProgressMap(prefs[Keys.REWARD_PROGRESS_JSON]).toMutableMap()
            if (rawMap.isEmpty()) {
                val legacy = (prefs[Keys.CAT_PUZZLE_PIECES] ?: 0).coerceAtLeast(0)
                val migrated = CatRewardsCatalog.normalizeProgressMap(CatRewardsCatalog.builtInCards, emptyMap(), legacy)
                rawMap.putAll(migrated)
            }
            for (meta in metas) {
                rawMap[meta.id] = 0
            }
            prefs[Keys.REWARD_PROGRESS_JSON] = serializeProgressMap(rawMap)
        }
    }

    suspend fun removeCustomReward(id: String): CustomRewardMeta? {
        var removed: CustomRewardMeta? = null
        context.dataStore.edit { prefs ->
            val current = parseCustomRewards(prefs[Keys.CUSTOM_REWARDS_JSON]).toMutableList()
            val idx = current.indexOfFirst { it.id == id }
            if (idx >= 0) {
                removed = current.removeAt(idx)
                prefs[Keys.CUSTOM_REWARDS_JSON] = serializeCustomRewards(current)
            }
            val rawMap = parseProgressMap(prefs[Keys.REWARD_PROGRESS_JSON]).toMutableMap()
            if (rawMap.remove(id) != null) {
                prefs[Keys.REWARD_PROGRESS_JSON] = serializeProgressMap(rawMap)
            }
        }
        return removed
    }

    suspend fun saveRewardProgressMap(map: Map<String, Int>, totalPieces: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REWARD_PROGRESS_JSON] = serializeProgressMap(map)
            prefs[Keys.CAT_PUZZLE_PIECES] = totalPieces.coerceAtLeast(0)
        }
    }

    suspend fun addCatPuzzlePieces(delta: Int) {
        if (delta <= 0) return
        context.dataStore.edit { prefs ->
            val customList = parseCustomRewards(prefs[Keys.CUSTOM_REWARDS_JSON])
            val merged = CatRewardsCatalog.mergeCards(customList)
            val legacy = (prefs[Keys.CAT_PUZZLE_PIECES] ?: 0).coerceAtLeast(0)
            val currentMap = CatRewardsCatalog.normalizeProgressMap(
                merged,
                parseProgressMap(prefs[Keys.REWARD_PROGRESS_JSON]),
                legacy
            )
            val outcome = CatRewardsCatalog.allocateNewPieces(merged, currentMap, delta)
            prefs[Keys.REWARD_PROGRESS_JSON] = serializeProgressMap(outcome.updatedMap)
            prefs[Keys.CAT_PUZZLE_PIECES] = CatRewardsCatalog.totalUnlockedPieces(merged, outcome.updatedMap)
        }
    }

    suspend fun resetCatRewards() {
        context.dataStore.edit { prefs ->
            prefs[Keys.CAT_PUZZLE_PIECES] = 0
            prefs[Keys.REWARD_PROGRESS_JSON] = "{}"
        }
    }

    private fun parseCustomRewards(jsonStr: String?): List<CustomRewardMeta> {
        if (jsonStr.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(jsonStr)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val title = obj.optString("title")
                    val filePath = obj.optString("filePath")
                    if (id.isBlank() || filePath.isBlank()) continue
                    add(
                        CustomRewardMeta(
                            id = id,
                            title = title.ifBlank { "专属奖励画片" },
                            caption = obj.optString("caption").ifBlank { "爸爸妈妈为你准备的惊喜画片！" },
                            filePath = filePath,
                            pieceCount = obj.optInt("pieceCount", CatRewardsCatalog.PIECES_PER_CARD),
                            createdAt = obj.optLong("createdAt", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeCustomRewards(list: List<CustomRewardMeta>): String {
        val arr = JSONArray()
        for (item in list) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("caption", item.caption)
                    put("filePath", item.filePath)
                    put("pieceCount", item.pieceCount)
                    put("createdAt", item.createdAt)
                }
            )
        }
        return arr.toString()
    }

    private fun parseProgressMap(jsonStr: String?): Map<String, Int> {
        if (jsonStr.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(jsonStr)
            val result = mutableMapOf<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.optInt(key, 0).coerceAtLeast(0)
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun serializeProgressMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        for ((k, v) in map) {
            obj.put(k, v.coerceAtLeast(0))
        }
        return obj.toString()
    }
}
