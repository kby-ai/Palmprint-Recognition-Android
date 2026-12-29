package com.kbyai.palmdemo

import android.graphics.Bitmap
import kotlin.random.Random

/** One enrolled palm. */
class PalmPerson(val name: String, val image: Bitmap, val template: ByteArray)

/** Enrolled palms. They are kept in memory until the app closes. */
object PalmStore {
    val people = ArrayList<PalmPerson>()

    @Synchronized
    fun add(image: Bitmap, template: ByteArray): PalmPerson {
        val person = PalmPerson("Person" + Random.nextInt(10000, 20000), image, template)
        people.add(person)
        return person
    }

    @Synchronized
    fun remove(person: PalmPerson) {
        people.remove(person)
    }

    /** A copy for matching, so the camera thread does not share the list with the UI. */
    @Synchronized
    fun snapshot(): List<PalmPerson> = ArrayList(people)
}
