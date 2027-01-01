package com.tabriz.siege

/** همه‌ی قوانین بازی؛ بدون وابستگی به اندروید تا قابل تست باشد. */
object Engine {
    const val MIN_PLAYERS = 6
    const val MAX_BREAD = 10

    private val courtNamed = listOf(Role.AYN_AL_DAWLA, Role.RAHIM_KHAN)
    private val cityNamed = listOf(
        Role.SATTAR_KHAN, Role.BAQER_KHAN, Role.HAKIM,
        Role.BAZAAR_INFORMANT, Role.BASKERVILLE, Role.SEQAT_OL_ISLAM
    )

    fun minCourt(mir: Boolean) = if (mir) 3 else 1
    fun maxCourt(playerCount: Int, mir: Boolean) = maxOf(minCourt(mir), (playerCount - 1) / 2)

    /** نقش‌هایی که با این تنظیمات پخش می‌شوند (پیش از بُر زدن). */
    fun rolePool(playerCount: Int, courtCount: Int, mir: Boolean): List<Role> {
        val court = courtNamed.toMutableList()
        if (mir) court.add(Role.MIR_HASHEM)
        while (court.size < courtCount) court.add(Role.SPY)
        val cityCount = playerCount - courtCount
        val city = cityNamed.toMutableList()
        while (city.size < cityCount) city.add(Role.MOJAHED)
        return court.take(courtCount) + city.take(cityCount)
    }

    fun newGame(s: Settings, random: kotlin.random.Random = kotlin.random.Random.Default): Game {
        val count = s.names.size
        val court = s.courtCount.coerceIn(minCourt(s.includeMirHashem), maxCourt(count, s.includeMirHashem))
        val roles = rolePool(count, court, s.includeMirHashem).shuffled(random)
        return Game(
            players = s.names.mapIndexed { i, n -> Player(i + 1, n, roles[i]) },
            bread = s.bread.coerceIn(1, MAX_BREAD),
            startBread = s.bread.coerceIn(1, MAX_BREAD)
        )
    }

    private fun Game.alive(role: Role) = players.find { it.role == role && it.alive }
    private fun Game.kill(ids: Set<Int>) =
        copy(players = players.map { if (it.id in ids) it.copy(alive = false) else it })

    private fun fallenLine(kind: String, p: Player, day: Int) = "$kind|${p.name}|${p.role.title}|$day"

    /** cause: آخرین اتفاقی که بازی را تمام کرده است. */
    fun endReason(winner: Team, breadOut: Boolean, cause: String): String = when {
        winner == Team.CONSTITUTIONALISTS -> when (cause) {
            "vote" -> "انجمن با رأی خود آخرین عامل دربار را بیرون راند."
            "shot" -> "تیر باقرخان کار آخرین عامل دربار را ساخت."
            "volunteer" -> "آخرین عامل دربار خود از شهر رفت."
            "expel" -> "آخرین عامل دربار از شهر اخراج شد."
            else -> "دربار به دست خود، آخرین یارش را از دست داد."
        }
        breadOut -> when (cause) {
            "sabotage" -> "خرابکاری در انبار، آخرین نان شهر را گرفت."
            "tie" -> "تفرقه‌ی انجمن، آخرین نان را بر باد داد."
            "shot" -> "تیر خطای باقرخان، شهر را بی‌نان کرد."
            "seqat" -> "آخرین نان، خون‌بهای یک جان شد."
            else -> "مرگ دو سردار، کمر شهر را شکست."
        }
        cause == "vote" || cause == "volunteer" || cause == "expel" || cause == "tie" ->
            "انجمن یاران خود را راند و دربار دست بالا یافت."
        else -> "شبیخون دربار، مدافعان را از پا انداخت."
    }

    fun checkVictory(g: Game, cause: String = "vote"): Game {
        val court = g.players.count { it.alive && it.role.team == Team.COURT }
        val city = g.players.count { it.alive && it.role.team == Team.CONSTITUTIONALISTS }
        // رأی دوبرابر، شهر را زنده نگه می‌دارد؛ محرومیت میرهاشم بعد از رأی‌گیری همان روز بی‌اثر است
        val today = if (g.votedToday) g.copy(mutedId = null) else g
        fun weight(team: Team) = g.players.filter { it.alive && it.role.team == team }.sumOf { voteWeight(today, it) }
        val (team, message) = when {
            g.bread + g.held <= 0 -> Team.COURT to "ذخیره‌ی نان شهر تمام شد و تبریز از پا درآمد."
            court == 0 -> Team.CONSTITUTIONALISTS to "همه‌ی عوامل دربار بیرون رانده شدند. تبریز ایستاد!"
            court >= city && weight(Team.COURT) >= weight(Team.CONSTITUTIONALISTS) ->
                Team.COURT to "دربار در شمار و رأی از شهر پیشی گرفت و شهر سقوط کرد."
            else -> return g
        }
        return g.copy(
            phase = GamePhase.GAME_OVER, winner = team, winnerMessage = message,
            endReason = endReason(team, g.bread + g.held <= 0, cause)
        )
    }

    /** وصیت باسکرویل و جریمه‌ی خروج هر دو رهبر. */
    private fun afterDeaths(g: Game, logs: MutableList<String>): Game {
        var s = g
        if (!s.willAnnounced && s.players.any { it.role == Role.BASKERVILLE && !it.alive }) {
            s = s.copy(willAnnounced = true)
            val heir = s.players.find { it.id == s.heirId && it.alive }
            if (heir != null) logs.add("بنا به وصیتی که رسیده، از این پس رأی ${heir.name} دو برابر است.")
        }
        fun out(role: Role) = s.players.any { it.role == role && !it.alive }
        if (!s.seqatBonusGiven && out(Role.SEQAT_OL_ISLAM)) {
            s = s.copy(bread = s.bread + 1, seqatBonusGiven = true)
            logs.add("یک نان به ذخیره‌ی شهر اضافه شد.")
        }
        if (!s.rahimBonusGiven && out(Role.RAHIM_KHAN)) {
            s = s.copy(bread = s.bread + 1, rahimBonusGiven = true)
            logs.add("یک نان به ذخیره‌ی شهر اضافه شد.")
        }
        val sattarDead = s.players.any { it.role == Role.SATTAR_KHAN && !it.alive }
        val baqerDead = s.players.any { it.role == Role.BAQER_KHAN && !it.alive }
        if (!s.leadersPenaltyApplied && sattarDead && baqerDead) {
            s = s.copy(bread = maxOf(0, s.bread - 1), leadersPenaltyApplied = true)
            logs.add("یک نان از ذخیره‌ی شهر کم شد.")
        }
        return s
    }

    private fun eliminate(g: Game, id: Int, logs: MutableList<String>, kind: String): Game {
        val p = g.players.find { it.id == id && it.alive } ?: return g
        if (p.role == Role.SATTAR_KHAN && g.sattarProtected) return g.copy(sattarProtected = false)
        val s = afterDeaths(g.kill(setOf(id)), logs)
        return s.copy(
            bread = g.bread, held = g.held + (s.bread - g.bread),
            fallen = s.fallen + fallenLine(kind, p, g.day),
            willHidden = g.willHidden || (s.willAnnounced && !g.willAnnounced && s.players.any { it.id == s.heirId && it.alive })
        )
    }

    /** اخراج دستی توسط راوی. */
    fun expel(g: Game, id: Int): Game {
        val p = g.players.find { it.id == id && it.alive } ?: return g
        val s = eliminate(g, id, mutableListOf(), "e")
        val text = if (s.players.first { it.id == id }.alive) flagLine(p.name) else "${p.name} از بازی خارج شد."
        return checkVictory(s.copy(voteText = text, history = s.history + "روز ${g.day}: $text"), "expel")
    }

    fun sattar(g: Game) = g.players.find { it.role == Role.SATTAR_KHAN }

    /** آیا این اتفاق ستارخان را بیرون می‌برد در حالی که هنوز پرچم سفید دارد؟ */
    fun flagCanSave(before: Game, after: Game): Boolean =
        sattar(before)?.alive == true && sattar(after)?.alive == false &&
            !before.whiteFlagUsed && !before.sattarSabotageUsed &&
            !(before.phase == GamePhase.NIGHT && before.night.sattarAct)

    private fun flagLine(name: String) = "$name ستارخان است؛ پرچم سفید برافراشت و در شهر ماند."

    fun useWhiteFlag(g: Game): Game =
        if (g.alive(Role.SATTAR_KHAN) == null || g.whiteFlagUsed || g.sattarSabotageUsed) g
        else g.copy(
            whiteFlagUsed = true, sattarProtected = true,
            sattarLocked = true, flagAtNight = g.phase == GamePhase.NIGHT
        )

    /** آیا دربار امشب از هدف گرفتن این بازیکن منع شده است؟ */
    fun isLocked(g: Game, p: Player) = g.sattarLocked && p.role == Role.SATTAR_KHAN

    // ---------- روز و رأی‌گیری ----------

    fun isHeir(g: Game, p: Player) = g.willAnnounced && g.heirId == p.id && p.alive
    fun voteWeight(g: Game, p: Player) = when {
        g.mutedId == p.id -> 0
        isHeir(g, p) -> 2
        else -> 1
    }

    fun totalWeight(g: Game) = g.players.filter { it.alive }.sumOf { voteWeight(g, it) }
    fun threshold(g: Game) = (totalWeight(g) + 1) / 2

    fun startVoting(g: Game) = g.copy(phase = GamePhase.VOTING, votes = emptyMap(), defendants = emptyList())

    fun isRevote(g: Game) = g.defendants.isNotEmpty()

    /** بازیکنانی که می‌توان به آن‌ها رأی داد: در رأی دوم فقط مدافعان. */
    fun candidates(g: Game) =
        g.players.filter { it.alive && (!isRevote(g) || it.id in g.defendants) }

    fun changeVote(g: Game, id: Int, delta: Int): Game {
        val v = ((g.votes[id] ?: 0) + delta).coerceIn(0, totalWeight(g))
        return g.copy(votes = g.votes + (id to v))
    }

    fun startRevote(g: Game) = g.copy(phase = GamePhase.VOTING, votes = emptyMap())

    /**
     * رأی اول: هر کس دست‌کم نصف آرا را بگیرد به دفاع می‌رود.
     * رأی دوم: با همان حد نصاب، بیشترین رأی اخراج می‌شود؛ تساوی یعنی کسی خارج نمی‌شود.
     */
    fun finishVoting(g: Game): Game {
        val need = threshold(g)
        // با دو مدافع یا بیشتر، در رأی دوم حد نصاب لازم نیست
        val open = isRevote(g) && candidates(g).size >= 2
        val passed = candidates(g).map { it.id }.filter { open || (need > 0 && (g.votes[it] ?: 0) >= need) }
        val back = g.copy(phase = GamePhase.DAY, votedToday = true, votes = emptyMap(), defendants = emptyList())
        if (passed.isEmpty()) {
            return back.copy(voteText = "هیچ‌کس به حد نصاب ($need رأی) نرسید و کسی خارج نشد.")
        }
        if (!isRevote(g)) {
            return g.copy(phase = GamePhase.DEFENSE, votes = emptyMap(), defendants = passed)
        }
        val top = passed.maxOf { g.votes[it] ?: 0 }
        val leaders = passed.filter { (g.votes[it] ?: 0) == top }
        if (leaders.size > 1) {
            return g.copy(phase = GamePhase.TIE, votes = emptyMap(), defendants = leaders)
        }
        val out = g.players.first { it.id == leaders[0] }
        val logs = mutableListOf<String>()
        val s = eliminate(back, out.id, logs, "v")
        val text = if (s.players.first { it.id == out.id }.alive) flagLine(out.name)
        else "${out.name} با $top رأی از شهر اخراج شد."
        return checkVictory(s.copy(voteText = text, history = s.history + "روز ${g.day}: $text"))
    }

    /** تساوی: یا یکی داوطلبانه خارج می‌شود، یا شهر یک نان از دست می‌دهد. */
    fun resolveTie(g: Game, volunteerId: Int?): Game {
        if (g.phase != GamePhase.TIE) return g
        val back = g.copy(phase = GamePhase.DAY, votedToday = true, defendants = emptyList())
        val volunteer = g.players.find { it.id == volunteerId && it.alive && it.id in g.defendants }
        if (volunteer == null) {
            return checkVictory(
                back.copy(
                    bread = maxOf(0, g.bread - 1),
                    voteText = "شهر به تصمیم نرسید و یک نان از دست رفت."
                ),
                "tie"
            )
        }
        val logs = mutableListOf<String>()
        val s = eliminate(back, volunteer.id, logs, "d")
        val text = "${volunteer.name} داوطلبانه از شهر بیرون رفت."
        return checkVictory(s.copy(voteText = text, history = s.history + "روز ${g.day}: $text"), "volunteer")
    }

    fun startIntroNight(g: Game) = g.copy(phase = GamePhase.INTRO_NIGHT)

    fun endIntroNight(g: Game) = g.copy(
        phase = GamePhase.DAY, day = 1, votedToday = false,
        players = g.players.map { it.copy(spoke = false, challenged = false) },
        report = listOf("معارفه تمام شد.", breadLine(g.bread))
    )

    // ---------- شب ----------

    fun breadLine(bread: Int) = "در انبار تبریز $bread نان مانده است."

    /** هر نقشی که در این بازی بوده، حتی اگر بیرون رفته باشد، بیدار می‌شود تا چیزی لو نرود. */
    fun isStepAvailable(g: Game, step: NightStep): Boolean {
        val role = when (step) {
            NightStep.COURT_AND_MIR, NightStep.RESOLVE -> return true
            NightStep.SATTAR -> Role.SATTAR_KHAN
            NightStep.BASKERVILLE -> Role.BASKERVILLE
            NightStep.HAKIM -> Role.HAKIM
            NightStep.SEQAT -> Role.SEQAT_OL_ISLAM
            NightStep.INFORMANT -> Role.BAZAAR_INFORMANT
            NightStep.BAQER -> Role.BAQER_KHAN
        }
        return g.players.any { it.role == role }
    }

    /** آیا صاحب این مرحله امشب واقعاً می‌تواند کاری بکند؟ */
    fun canAct(g: Game, step: NightStep): Boolean = when (step) {
        NightStep.COURT_AND_MIR -> g.players.any { it.alive && it.role.team == Team.COURT }
        NightStep.SATTAR -> g.alive(Role.SATTAR_KHAN) != null && !g.whiteFlagUsed && !g.sattarSabotageUsed
        NightStep.BASKERVILLE -> g.alive(Role.BASKERVILLE) != null
        NightStep.HAKIM -> g.alive(Role.HAKIM) != null
        NightStep.SEQAT -> g.alive(Role.SEQAT_OL_ISLAM) != null && !g.seqatUsed && g.bread > 0
        NightStep.INFORMANT -> g.alive(Role.BAZAAR_INFORMANT) != null
        NightStep.BAQER -> g.alive(Role.BAQER_KHAN) != null && (!g.baqerShotUsed || !g.baqerShieldUsed)
        NightStep.RESOLVE -> true
    }

    private fun stepFrom(g: Game, index: Int) =
        NightStep.entries.drop(index).first { isStepAvailable(g, it) }

    fun startNight(g: Game): Game {
        val s = g.copy(
            phase = GamePhase.NIGHT, night = NightChoice(), mutedId = null,
            players = g.players.map { it.copy(challenged = false, spoke = false) }
        )
        return s.copy(step = stepFrom(s, 0))
    }

    fun nextStep(g: Game) = g.copy(step = stepFrom(g, g.step.ordinal + 1))

    fun previousStep(g: Game): Game {
        val prev = NightStep.entries.take(g.step.ordinal).lastOrNull { isStepAvailable(g, it) }
        return if (prev == null) g else g.copy(step = prev)
    }

    fun canSabotage(g: Game) = g.alive(Role.RAHIM_KHAN) != null && g.sabotageCount < 2

    fun canHeal(g: Game, p: Player) =
        p.id != g.hakimLastTarget && !(p.role == Role.HAKIM && g.hakimSelfUsed)

    fun isRumor(role: Role) =
        (role.team == Team.COURT && role != Role.AYN_AL_DAWLA) ||
            role == Role.BASKERVILLE || role == Role.SEQAT_OL_ISLAM

    private fun morningReport(before: Game, after: Game, dead: Set<Int>, bread: Int): List<String> {
        val n = before.night
        val lines = mutableListOf<String>()
        after.players.filter { it.id in dead }.forEach { lines.add("دیشب ${it.name} به خاک افتاد.") }
        if (before.sattarProtected) {
            sattar(before)?.let { lines.add("دیشب به جان ${it.name} سوءقصد شد. " + flagLine(it.name)) }
        }
        if (lines.isEmpty()) lines.add("شب بی‌خون گذشت.")
        rumorTarget(before)?.let { if (isRumor(it.role)) lines.add("${it.name} دیشب در بازار با کیسه‌ی آرد دیده شد.") }
        after.players.find { it.id == after.mutedId && it.alive }?.let {
            lines.add("تفرقه‌افکنی میرهاشم کار خودش را کرد؛ ${it.name} امروز حق رأی ندارد.")
        }
        if (before.willHidden || (after.willAnnounced && !before.willAnnounced)) {
            after.players.find { it.id == after.heirId && it.alive }?.let {
                lines.add("بنا به وصیت باسکرویل، رأی ${it.name} از امروز دو برابر است.")
            }
        }
        val change = bread - before.bread
        lines.add(
            breadLine(bread) + when {
                change > 0 -> " ($change نان بیشتر از دیروز)"
                change < 0 -> " (${-change} نان کمتر از دیروز)"
                else -> ""
            }
        )
        return lines
    }

    /** کسی که خبرچین امشب واقعاً استعلامش کرده است. */
    private fun rumorTarget(g: Game): Player? =
        if (g.alive(Role.BAZAAR_INFORMANT) == null) null
        else g.players.find { it.id == g.night.informantTarget && it.role != Role.BAZAAR_INFORMANT }

    private fun nightRecord(g: Game, dead: Set<Int>): String {
        val n = g.night
        fun name(id: Int?) = g.players.find { it.id == id }?.name
        val court = when (n.courtAction) {
            CourtAction.KILL -> "دربار قصد جان ${name(n.courtTarget)} کرد"
            CourtAction.SABOTAGE -> "دربار خرابکاری کرد"
            CourtAction.SIXTH_SENSE -> "دربار حدس زد ${name(n.courtTarget)} ${n.guessedRole?.title} است"
            CourtAction.NONE -> "دربار دست نگه داشت"
        }
        val parts = listOfNotNull(
            court,
            name(n.mirTarget)?.let { "میرهاشم رأی $it را گرفت" },
            if (n.sattarAct) "ستارخان راه خرابکاران را بست" else null,
            if (n.baskervilleSacrifice) "باسکرویل جان فدا کرد" else null,
            name(n.hakimTarget)?.let { "حکیم بر بالین $it رفت" },
            if (n.seqatAct) "ثقةالاسلام پادرمیانی کرد" else null,
            rumorTarget(g)?.let { "خبرچین ${it.name} را پایید (${if (isRumor(it.role)) "مثبت" else "منفی"})" },
            name(n.baqerTarget)?.let { "باقرخان به $it شلیک کرد" },
            g.players.filter { it.id in dead }.takeIf { it.isNotEmpty() }
                ?.let { list -> "کشته: " + list.joinToString(" و ") { "${it.name} (${it.role.title})" } }
        )
        return "شب ${g.day}: " + parts.joinToString("، ") + "."
    }

    fun resolveNight(g: Game): Game {
        val n = g.night
        var s = g
        val logs = mutableListOf<String>()
        val dead = mutableSetOf<Int>()
        var sabotaged = false
        var paid = false
        var saved = 0
        var shot: Player? = null
        val baskerville = g.alive(Role.BASKERVILLE)

        fun sacrifice() {
            val b = baskerville ?: return
            s = s.copy(sacrificeUsed = true)
            dead.add(b.id)
            logs.add("${b.name} دیشب کشته شد.")
        }
        val wantsSacrifice = n.baskervilleSacrifice && !g.sacrificeUsed

        when (n.courtAction) {
            CourtAction.SABOTAGE -> if (canSabotage(g)) {
                when {
                    // اگر ستارخان خنثی کند، باسکرویل بیهوده فدا نمی‌شود
                    n.sattarAct -> {
                        s = s.copy(sattarSabotageUsed = true)
                        logs.add("خرابکاری (${n.sabotageType.title}) خنثی شد و نانی کم نشد.")
                    }
                    wantsSacrifice -> {
                        sacrifice()
                        logs.add("خرابکاری (${n.sabotageType.title}) خنثی شد.")
                    }
                    else -> {
                        sabotaged = true
                        s = s.copy(sabotageCount = s.sabotageCount + 1, bread = maxOf(0, s.bread - 1))
                        logs.add("خرابکاری در شهر: یک نان از ذخیره کم شد.")
                    }
                }
            }
            CourtAction.KILL -> {
                if (wantsSacrifice) sacrifice()
                if (n.sattarAct) s = s.copy(sattarSabotageUsed = true)
                val t = g.players.find { it.id == n.courtTarget && it.alive }
                if (t != null) {
                    val protected = (t.role == Role.SATTAR_KHAN && g.sattarProtected) || isLocked(g, t) ||
                        (t.role == Role.BAQER_KHAN && n.baqerShield) ||
                        t.id == n.hakimTarget
                    if (n.seqatAct && !g.seqatUsed && g.bread > 0) {
                        // پیام صبح عمداً توانایی پنهان را لو نمی‌دهد
                        paid = true
                        s = s.copy(seqatUsed = true, bread = maxOf(0, s.bread - 1))
                    } else if (!protected) {
                        dead.add(t.id)
                        logs.add("${t.name} دیشب کشته شد.")
                    } else if (t.id == n.hakimTarget) {
                        saved = 1
                    }
                }
            }
            CourtAction.SIXTH_SENSE -> {
                if (wantsSacrifice) sacrifice()
                if (n.sattarAct) s = s.copy(sattarSabotageUsed = true)
                val t = g.players.find { it.id == n.courtTarget && it.alive }
                if (t != null && t.role == n.guessedRole && t.id !in dead &&
                    !(t.role == Role.SATTAR_KHAN && g.sattarProtected) && !isLocked(g, t)
                ) {
                    dead.add(t.id)
                    logs.add("${t.name} دیشب کشته شد.")
                }
            }
            CourtAction.NONE -> if (wantsSacrifice) sacrifice()
        }

        if (n.mirTarget != null && !g.mirUsed && g.players.none { it.id == n.mirTarget && it.role == Role.MIR_HASHEM }) s = s.copy(mirUsed = true, mutedId = n.mirTarget)

        if (n.baqerTarget != null && !g.baqerShotUsed &&
            g.players.none { it.id == n.baqerTarget && it.role == Role.BAQER_KHAN }
        ) {
            s = s.copy(baqerShotUsed = true)
            val t = g.players.find { it.id == n.baqerTarget && it.alive }
            if (t != null && t.id !in dead && !(t.role == Role.SATTAR_KHAN && g.sattarProtected)) {
                if (t.role == Role.AYN_AL_DAWLA && !g.aynImmuneUsed) {
                    s = s.copy(aynImmuneUsed = true)
                } else {
                    dead.add(t.id)
                    shot = t
                    if (t.role.team == Team.CONSTITUTIONALISTS) s = s.copy(bread = maxOf(0, s.bread - 1))
                    logs.add("${t.name} دیشب کشته شد.")
                }
            }
        }

        if (n.baqerShield) s = s.copy(baqerShieldUsed = true)
        val hakim = g.players.find { it.role == Role.HAKIM }
        s = s.copy(
            hakimLastTarget = n.hakimTarget,
            hakimSelfUsed = s.hakimSelfUsed || (n.hakimTarget != null && n.hakimTarget == hakim?.id)
        )

        s = afterDeaths(s.kill(dead), mutableListOf())
        val bread = maxOf(0, s.bread + g.held)
        val report = morningReport(g, s, dead, bread)
        val gone = g.players.filter { it.id in dead && it.alive }.map { fallenLine("n", it, g.day) }
        s = s.copy(bread = bread, held = 0, willHidden = false, fallen = s.fallen + gone, hakimSaves = s.hakimSaves + saved)
        val courtLeft = s.players.any { it.alive && it.role.team == Team.COURT }
        val victim = shot
        val cause = when {
            !courtLeft && victim?.role?.team == Team.COURT -> "shot"
            bread <= 0 && s.leadersPenaltyApplied && !g.leadersPenaltyApplied -> "leaders"
            bread <= 0 && victim?.role?.team == Team.CONSTITUTIONALISTS -> "shot"
            bread <= 0 && paid -> "seqat"
            bread <= 0 && sabotaged -> "sabotage"
            bread <= 0 -> "leaders"
            else -> "night"
        }

        return checkVictory(
            s.copy(
                phase = GamePhase.DAY, day = s.day + 1, report = report, voteText = "",
                votedToday = false, votes = emptyMap(), defendants = emptyList(), sattarProtected = false,
                night = NightChoice(), sattarLocked = g.flagAtNight, flagAtNight = false, history = s.history + nightRecord(g, dead),
                players = s.players.map { it.copy(challenged = false, spoke = false) }
            ),
            cause
        )
    }
}
