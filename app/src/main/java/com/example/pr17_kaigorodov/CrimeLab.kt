package com.example.pr17_kaigorodov

import java.util.UUID

/**
 * Хранилище преступлений. Список живет, пока работает процесс приложения,
 * поэтому выбранный подозреваемый сохраняется в записи и виден в списке.
 */
object CrimeLab {

    private val crimeList = mutableListOf<Crime>()

    val crimes: List<Crime>
        get() = crimeList

    fun addCrime(): Crime {
        val crime = Crime()
        crimeList.add(0, crime)
        return crime
    }

    fun getCrime(id: UUID): Crime? = crimeList.find { it.id == id }
}
