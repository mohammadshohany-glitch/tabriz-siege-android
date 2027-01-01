package com.tabriz.siege

import java.net.URLDecoder
import java.net.URLEncoder

/** تبدیل تنظیمات و وضعیت بازی به متن ساده برای ذخیره. */
object Codec {
    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
    private fun dec(s: String) = URLDecoder.decode(s, "UTF-8")
    private fun pack(m: Map<String, Any?>) =
        m.entries.filter { it.value != null }.joinToString("\n") { "${it.key}=${enc(it.value.toString())}" }
    private fun unpack(s: String) =
        s.lines().filter { '=' in it }.associate { it.substringBefore('=') to dec(it.substringAfter('=')) }
    private fun list(items: List<String>) = items.joinToString(",") { enc(it) }
    private fun unlist(s: String?) = if (s.isNullOrEmpty()) emptyList() else s.split(",").map { dec(it) }

    fun encode(s: Settings): String = pack(
        mapOf(
            "names" to list(s.names), "court" to s.courtCount, "mir" to s.includeMirHashem,
            "music" to s.nightMusic, "effects" to s.effects,
            "musicVol2" to s.musicVolume, "fxVol2" to s.effectsVolume, "custom" to list(s.customSounds), "bread" to s.bread
        )
    )

    fun decodeSettings(text: String): Settings {
        val m = unpack(text)
        val d = Settings()
        return Settings(
            names = unlist(m["names"]),
            courtCount = m["court"]?.toIntOrNull() ?: d.courtCount,
            includeMirHashem = m["mir"].toBoolean(),
            nightMusic = m["music"] ?: d.nightMusic,
            effects = m["effects"]?.toBoolean() ?: true,
            musicVolume = m["musicVol2"]?.toIntOrNull() ?: d.musicVolume,
            effectsVolume = m["fxVol2"]?.toIntOrNull() ?: d.effectsVolume,
            customSounds = unlist(m["custom"]),
            bread = m["bread"]?.toIntOrNull() ?: d.bread
        )
    }

    fun encode(g: Game): String {
        val n = g.night
        return pack(
            mapOf(
                "players" to list(g.players.map {
                    list(listOf(it.id.toString(), it.name, it.role.name, it.alive.toString(), it.challenged.toString(), it.seenCard.toString(), it.spoke.toString()))
                }),
                "phase" to g.phase, "day" to g.day, "bread" to g.bread, "held" to g.held, "willHidden" to g.willHidden, "sab" to g.sabotageCount,
                "penalty" to g.leadersPenaltyApplied, "seqatBonus" to g.seqatBonusGiven, "rahimBonus" to g.rahimBonusGiven, "winner" to g.winner, "winnerMsg" to g.winnerMessage,
                "report" to list(g.report), "voteText" to g.voteText, "voted" to g.votedToday,
                "votes" to list(g.votes.map { "${it.key}:${it.value}" }),
                "ayn" to g.aynImmuneUsed, "mirUsed" to g.mirUsed, "muted" to g.mutedId,
                "flag" to g.whiteFlagUsed, "sattarSab" to g.sattarSabotageUsed, "sattarProt" to g.sattarProtected, "sattarLock" to g.sattarLocked, "flagNight" to g.flagAtNight,
                "heir" to g.heirId, "will" to g.willAnnounced, "sacrifice" to g.sacrificeUsed,
                "hakimLast" to g.hakimLastTarget, "hakimSelf" to g.hakimSelfUsed, "seqat" to g.seqatUsed,
                "shot" to g.baqerShotUsed, "shield" to g.baqerShieldUsed, "step" to g.step, "defendants" to list(g.defendants.map { it.toString() }),
                "history" to list(g.history), "startBread" to g.startBread, "fallen" to list(g.fallen), "saves" to g.hakimSaves, "reason" to g.endReason, "nAction" to n.courtAction, "nSab" to n.sabotageType, "nTarget" to n.courtTarget,
                "nGuess" to n.guessedRole, "nMir" to n.mirTarget, "nSattar" to n.sattarAct,
                "nSacrifice" to n.baskervilleSacrifice, "nHakim" to n.hakimTarget, "nSeqat" to n.seqatAct,
                "nInformant" to n.informantTarget, "nBaqer" to n.baqerTarget, "nShield" to n.baqerShield
            )
        )
    }

    /** اگر متن خراب یا از نسخه‌ی دیگری باشد null برمی‌گرداند. */
    fun decodeGame(text: String): Game? = runCatching {
        val m = unpack(text)
        fun int(k: String) = m[k]?.toInt()
        fun bool(k: String) = m[k].toBoolean()
        Game(
            players = unlist(m.getValue("players")).map {
                val f = unlist(it)
                Player(f[0].toInt(), f[1], Role.valueOf(f[2]), f[3].toBoolean(), f[4].toBoolean(), f[5].toBoolean(), f.getOrNull(6).toBoolean())
            },
            phase = GamePhase.valueOf(m.getValue("phase")),
            day = int("day")!!, held = int("held") ?: 0, willHidden = bool("willHidden"), bread = int("bread")!!, sabotageCount = int("sab")!!,
            leadersPenaltyApplied = bool("penalty"),
            seqatBonusGiven = bool("seqatBonus"), rahimBonusGiven = bool("rahimBonus"),
            winner = m["winner"]?.let { Team.valueOf(it) }, winnerMessage = m["winnerMsg"].orEmpty(),
            report = unlist(m["report"]), voteText = m["voteText"].orEmpty(), votedToday = bool("voted"),
            votes = unlist(m["votes"]).associate { it.substringBefore(':').toInt() to it.substringAfter(':').toInt() },
            aynImmuneUsed = bool("ayn"), mirUsed = bool("mirUsed"), mutedId = int("muted"),
            whiteFlagUsed = bool("flag"), sattarSabotageUsed = bool("sattarSab"), sattarProtected = bool("sattarProt"), sattarLocked = bool("sattarLock"), flagAtNight = bool("flagNight"),
            heirId = int("heir"), willAnnounced = bool("will"), sacrificeUsed = bool("sacrifice"),
            hakimLastTarget = int("hakimLast"), hakimSelfUsed = bool("hakimSelf"), seqatUsed = bool("seqat"),
            baqerShotUsed = bool("shot"), baqerShieldUsed = bool("shield"),
            defendants = unlist(m["defendants"]).map { it.toInt() },
            history = unlist(m["history"]),
            startBread = int("startBread") ?: 3, fallen = unlist(m["fallen"]), hakimSaves = int("saves") ?: 0,
            endReason = m["reason"].orEmpty(),
            step = NightStep.valueOf(m.getValue("step")),
            night = NightChoice(
                courtAction = CourtAction.valueOf(m.getValue("nAction")),
                sabotageType = SabotageType.valueOf(m.getValue("nSab")),
                courtTarget = int("nTarget"), guessedRole = m["nGuess"]?.let { Role.valueOf(it) },
                mirTarget = int("nMir"), sattarAct = bool("nSattar"), baskervilleSacrifice = bool("nSacrifice"),
                hakimTarget = int("nHakim"), seqatAct = bool("nSeqat"), informantTarget = int("nInformant"),
                baqerTarget = int("nBaqer"), baqerShield = bool("nShield")
            )
        )
    }.getOrNull()
}
