package com.tabriz.siege

/** متن‌هایی که راوی بلند می‌خواند. */
object Narration {
    const val INTRO_DAY = "اهالی تبریز، خودتان را معرفی کنید."
    const val DAY = "اهالی تبریز، وقت گفت‌وگوست."
    const val VOTE = "به که بدگمانید؟"
    const val DEFENSE = "حرف دلت را بزن؛ یک دقیقه وقت داری."
    const val REVOTE = "حکم آخر را بدهید."
    const val TIE = "کسی جوانمردی می‌کند؟ وگرنه یک نان می‌رود."
    const val INTRO_NIGHT = "تبریز بخوابد. دربار بیدار شود و همدیگر را بشناسد."
    const val MORNING = "تبریز، صبح شد!"

    fun night(step: NightStep, mirInGame: Boolean): String = when (step) {
        NightStep.COURT_AND_MIR -> "دربار، بیدار شو. امشب چه در سر داری؟" +
            if (mirInGame) " میرهاشم، رأی که را می‌خری؟" else ""
        NightStep.SATTAR -> "سردار، راه خرابکاران را می‌بندی؟"
        NightStep.BASKERVILLE -> "باسکرویل، وصیتت با که؟ جان فدا می‌کنی؟"
        NightStep.HAKIM -> "حکیم، بر بالین که می‌روی؟"
        NightStep.SEQAT -> "ثقةالاسلام، نانی می‌دهی تا خونی نریزد؟"
        NightStep.INFORMANT -> "خبرچین، از که خبر می‌خواهی؟"
        NightStep.BAQER -> "سالار، شلیک می‌کنی یا سنگر می‌گیری؟"
        NightStep.RESOLVE -> "سپیده نزدیک است…"
    }
}
