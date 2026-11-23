package com.example.data

import com.example.model.PinyinCategory
import com.example.model.PinyinItem

object PinyinCurriculum {
    val allItems: List<PinyinItem> by lazy {
        InitialsData.all + FinalsAndWholeData.finals + FinalsAndWholeData.wholeSyllables
    }

    fun getByCategory(category: PinyinCategory?): List<PinyinItem> {
        return if (category == null) allItems else allItems.filter { it.category == category }
    }

    fun findById(id: String): PinyinItem? = allItems.find { it.id == id }
}
