package dev.claralivia.projector

import dev.claralivia.projector.apps.moved
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoritesOrderTest {
    private val list = listOf("a", "b", "c")

    @Test
    fun movesOnePositionInEitherDirection() {
        assertEquals(listOf("b", "a", "c"), list.moved("b", -1))
        assertEquals(listOf("a", "c", "b"), list.moved("b", +1))
    }

    @Test
    fun keepsTheListAtTheEdgesAndForUnknownItems() {
        assertEquals(list, list.moved("a", -1))
        assertEquals(list, list.moved("c", +1))
        assertEquals(list, list.moved("z", +1))
    }
}
