package dev.claralivia.projector.home

import androidx.annotation.StringRes
import dev.claralivia.projector.R

/** "Bom dia", "Boa tarde" or "Boa noite" for the hour of the day (0..23). */
@StringRes
fun greetingFor(hour: Int): Int = when (hour) {
    in 5..11 -> R.string.greeting_morning
    in 12..17 -> R.string.greeting_afternoon
    else -> R.string.greeting_evening
}
