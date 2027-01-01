package com.tabriz.siege

enum class Team(val title: String) {
    CONSTITUTIONALISTS("مشروطه‌خواهان"),
    COURT("دربار")
}

enum class Role(val title: String, val team: Team, val history: String, val abilitySummary: String) {
    AYN_AL_DAWLA(
        "عین‌الدوله",
        Team.COURT,
        "عبدالمجید میرزا عین‌الدوله، شاهزاده قاجار و صدراعظم مستبد، از سرسخت‌ترین مخالفان مشروطه بود. او پس از به توپ بستن مجلس، از سوی محمدعلی‌شاه مأمور سرکوب تبریز شد و فرماندهی محاصره‌ی طولانی و گرسنگی دادن به مردم شهر را بر عهده گرفت.\n\nبا وجود محاصره‌ی چندماهه و فشار اقتصادی بر مردم تبریز، مقاومت مشروطه‌خواهان و فشار نیروهای آزادی‌خواه باعث شد او در نهایت نتواند شهر را به‌طور کامل به زانو درآورد و سرنوشت سیاسی‌اش با شکست استبداد صغیر گره خورد.",
        "رهبر تیم دربار؛ در برابر اولین شلیک باقرخان مصون است."
    ),
    RAHIM_KHAN(
        "رحیم‌خان",
        Team.COURT,
        "رحیم‌خان چلبیانلو از سران ایل قره‌داغ و فرمانده‌ی سواران ضد مشروطه در آذربایجان بود. او در جریان محاصره‌ی تبریز بارها مسیرهای تدارکاتی و راه‌های رسیدن آذوقه به شهر را ناامن کرد و به غارت و فشار بر روستاهای اطراف پرداخت.\n\nحضور او یکی از عوامل اصلی تشدید قحطی و کمبود نان در تبریز بود. با سقوط محمدعلی‌شاه و پیروزی مشروطه‌خواهان، قدرت او در منطقه در هم شکست و از صحنه‌ی سیاسی حذف شد.",
        "تا زمانی که زنده باشد، دربار می‌تواند حداکثر دو بار عملیات خرابکاری نان انجام دهد."
    ),
    SPY(
        "جاسوس",
        Team.COURT,
        "در جریان محاصره‌ی ۱۱ ماهه‌ی تبریز، علاوه بر درگیری‌های مسلحانه در سنگرها، جنگ اطلاعاتی و نفوذ نیز جریان داشت. عوامل دربار می‌کوشیدند از وضعیت انبارهای آذوقه، روحیه‌ی مدافعان و محل استقرار رهبران مقاومت خبر بگیرند.\n\nاین اطلاعات گاهی برای ایجاد تفرقه میان محله‌های تبریز یا تضعیف مقاومت درونی شهر به کار می‌رفت و هوشیاری مشروطه‌خواهان برای شناسایی نفوذی‌ها اهمیت حیاتی داشت.",
        "عضو تیم دربار؛ در تصمیم‌گیری شبانه‌ی دربار مشارکت دارد."
    ),
    MIR_HASHEM(
        "میرهاشم",
        Team.COURT,
        "میرهاشم دوه‌چی از روحانیون و رهبران محله‌ی دوه‌چی تبریز بود که در آغاز از مشروطه سخن می‌گفت، اما پس از اختلاف با انجمن تبریز و پیوند با دربار، به صف مخالفان مشروطه پیوست و محله‌ی دوه‌چی را به پایگاه ضد مشروطه تبدیل کرد.\n\nاو در ایجاد شکاف داخلی در تبریز و همراهی با محاصره‌کنندگان نقش مهمی داشت و فعالیت‌هایش نبردهای خیابانی سنگینی را در شهر رقم زد.",
        "یک بار در طول بازی می‌تواند یک بازیکن را در شب هدف بگیرد تا روز بعد حق رأی نداشته باشد."
    ),
    SATTAR_KHAN(
        "ستارخان",
        Team.CONSTITUTIONALISTS,
        "ستارخان، ملقب به سردار ملی، یکی از برجسته‌ترین رهبران مقاومت مسلحانه در تبریز بود. پس از آنکه بسیاری از محله‌ها در برابر فشار نیروهای دولتی پرچم سفید تسلیم بالا بردند، او در محله‌ی امیرخیز ایستادگی کرد و پرچم‌های سفید را پایین آورد.\n\nشجاعت و سازماندهی او روحیه را به مردم بازگرداند و باعث شد تبریز در طول محاصره‌ی سخت مقاومت کند تا راه برای پیروزی نهایی مشروطه‌خواهان و فتح تهران هموار شود.",
        "پرچم سفید: یک بار، لحظه‌ی کشته یا اخراج شدن، هویتش فاش می‌شود و می‌ماند و دربار یک شب نمی‌تواند هدفش بگیرد. یا به‌جای آن، یک بار خرابکاری دربار را خنثی می‌کند."
    ),
    BAQER_KHAN(
        "باقرخان",
        Team.CONSTITUTIONALISTS,
        "باقرخان، ملقب به سالار ملی، از رهبران اصلی مشروطه‌خواهان در محله‌ی خیابان تبریز بود. او همراه با ستارخان، دفاع از سنگرهای شهر را هدایت می‌کرد و در برابر حملات نیروهای دولتی و محاصره‌کنندگان ایستادگی نشان داد.\n\nهمراهی و همدلی ستارخان و باقرخان ستون فقرات مقاومت تبریز بود و تا امروز نام آن دو به‌عنوان نماد پایداری در تاریخ مشروطه‌ی ایران کنار هم یاد می‌شود.",
        "یک‌بارمصرف: شلیک شبانه و یک سپر دفاعی شخصی."
    ),
    HAKIM(
        "حکیم",
        Team.CONSTITUTIONALISTS,
        "در ماه‌های سخت محاصره‌ی تبریز، کمبود دارو، قحطی و مجروح شدن مدافعان در درگیری‌های خیابانی جان بسیاری را تهدید می‌کرد. پزشکان و حکیمان دلسوز در خانه‌ها و درمانگاه‌های موقت، با حداقل امکانات به مداوای مجروحان و بیماران می‌پرداختند.\n\nکار بی‌سروصدای آن‌ها در حفظ جان مردم و جنگجویان، نقش مهمی در تداوم مقاومت تبریز در برابر محاصره داشت.",
        "هر شب یک نفر را درمان و از قتل دربار محافظت می‌کند (دو شب پیاپی یک نفر و بیش از یک بار خودش مجاز نیست)."
    ),
    BAZAAR_INFORMANT(
        "خبرچین بازار",
        Team.CONSTITUTIONALISTS,
        "بازار تبریز در دوران مشروطه قلب تپنده‌ی اقتصاد، خبررسانی و همبستگی مردم بود. بازاریان و کسبه نه‌تنها هزینه‌ی مقاومت را تأمین می‌کردند، بلکه نخستین کسانی بودند که از جابه‌جایی غیرعادی آرد، احتکار یا رفت‌وآمد افراد مشکوک باخبر می‌شدند.\n\nشایعات و اخبار دقیقِ برخاسته از بازار، بارها به مشروطه‌خواهان کمک کرد تا نقض عهدها و خرابکاری‌ها را زودتر تشخیص دهند.",
        "هر شب یک نفر را استعلام می‌کند. اگر مثبت باشد، صبح اعلام می‌شود که او با کیسه‌ی آرد دیده شده."
    ),
    BASKERVILLE(
        "باسکرویل",
        Team.CONSTITUTIONALISTS,
        "هوارد باسکرویل معلم جوان آمریکایی بود که در مدرسه‌ی مموریال تبریز تدریس می‌کرد. او با دیدن مقاومت و رنج مردم در جریان محاصره، تصمیم گرفت بی‌طرفی را کنار بگذارد و به صف مشروطه‌خواهان بپیوندد.\n\nاو در آموزش نیروهای جوان نقش داشت و در نبرد برای شکستن حلقه‌ی محاصره جان خود را از دست داد. نام او در تاریخ ایران به‌عنوان دوستدار آزادی و همراهِ صادق مردم تبریز ماندگار شد.",
        "می‌تواند یک‌بار برای خنثی‌سازی خرابکاری فداکاری کند؛ با مرگش رأی وارث وصیت او دو برابر می‌شود."
    ),
    SEQAT_OL_ISLAM(
        "ثقةالاسلام تبریزی",
        Team.CONSTITUTIONALISTS,
        "میرزا علی‌آقا تبریزی، معروف به ثقةالاسلام تبریزی، از عالمان روشنفکر، خوش‌نام و مشروطه‌خواه تبریز بود. او با وجود احترام فراوان در میان مردم، همواره برای آرام کردن التهاب‌ها، جلوگیری از خون‌ریزی بی‌مورد و حفظ وحدت میان محله‌های شهر می‌کوشید.\n\nنقش میانجی‌گرانه و اخلاق‌محور او در بحران‌های تبریز جایگاهی ویژه داشت و سرانجام نیز در مسیر ایستادگی برای استقلال شهر به دست نیروهای بیگانه به شهادت رسید.",
        "یک بار در بازی می‌تواند با پرداخت ۱ واحد نان، قتل شبانه‌ی دربار را متوقف کند."
    ),
    MOJAHED(
        "مجاهد عادی",
        Team.CONSTITUTIONALISTS,
        "ستون اصلی مقاومت تبریز، مردم عادی، پیشه‌وران و جوانان فداکاری بودند که نام بسیاری از آنان در کتاب‌های تاریخ ثبت نشده است. آن‌ها با نان کم و سلاح‌های ساده، ماه‌ها در سنگرها بیدار ماندند تا شهر سقوط نکند.\n\nفداکاری جمعی و استقامت این مجاهدان بی‌نام بود که به رهبران مقاومت امکان داد در برابر محاصره‌ی طولانی ایستادگی کنند و سرنوشت مشروطه را رقم بزنند.",
        "عضو تیم مشروطه‌خواهان؛ در بحث روزانه و رأی‌گیری نقش کلیدی دارد."
    )
}

enum class GamePhase { ROLE_REVEAL, INTRO_DAY, INTRO_NIGHT, DAY, VOTING, DEFENSE, TIE, NIGHT, GAME_OVER }
enum class CourtAction { NONE, KILL, SABOTAGE, SIXTH_SENSE }
enum class SabotageType(val title: String) {
    BURN("آتش زدن انبار آذوقه"),
    HOARD("احتکار و تصاحب نان شهر")
}
enum class NightStep(val title: String) {
    COURT_AND_MIR("تیم دربار و میرهاشم"),
    SATTAR("ستارخان"),
    BASKERVILLE("باسکرویل"),
    HAKIM("حکیم"),
    SEQAT("ثقةالاسلام تبریزی"),
    INFORMANT("خبرچین بازار"),
    BAQER("باقرخان"),
    RESOLVE("پایان شب")
}

data class Player(
    val id: Int,
    val name: String,
    val role: Role,
    val alive: Boolean = true,
    val challenged: Boolean = false,
    val seenCard: Boolean = false,
    /** نوبت صحبت امروزش تمام شده است. */
    val spoke: Boolean = false
)

data class NightChoice(
    val courtAction: CourtAction = CourtAction.NONE,
    val sabotageType: SabotageType = SabotageType.BURN,
    val courtTarget: Int? = null,
    val guessedRole: Role? = null,
    val mirTarget: Int? = null,
    val sattarAct: Boolean = false,
    val baskervilleSacrifice: Boolean = false,
    val hakimTarget: Int? = null,
    val seqatAct: Boolean = false,
    val informantTarget: Int? = null,
    val baqerTarget: Int? = null,
    val baqerShield: Boolean = false
)

data class Game(
    val players: List<Player>,
    val phase: GamePhase = GamePhase.ROLE_REVEAL,
    val day: Int = 0,
    val bread: Int = 3,
    /** تغییر نانِ ناشی از خروج‌های روز که تا صبح بعد اعلام و اعمال نمی‌شود. */
    val held: Int = 0,
    /** وارث وصیت تعیین شده ولی هنوز اعلام نشده است. */
    val willHidden: Boolean = false,
    val sabotageCount: Int = 0,
    val leadersPenaltyApplied: Boolean = false,
    val seqatBonusGiven: Boolean = false,
    val rahimBonusGiven: Boolean = false,
    val winner: Team? = null,
    val winnerMessage: String = "",
    val report: List<String> = emptyList(),
    val voteText: String = "",
    val votedToday: Boolean = false,
    val votes: Map<Int, Int> = emptyMap(),
    val aynImmuneUsed: Boolean = false,
    val mirUsed: Boolean = false,
    val mutedId: Int? = null,
    val whiteFlagUsed: Boolean = false,
    val sattarSabotageUsed: Boolean = false,
    val sattarProtected: Boolean = false,
    /** پس از برافراشتن پرچم، دربار یک شب نمی‌تواند ستارخان را هدف بگیرد. */
    val sattarLocked: Boolean = false,
    val flagAtNight: Boolean = false,
    val heirId: Int? = null,
    val willAnnounced: Boolean = false,
    val sacrificeUsed: Boolean = false,
    val hakimLastTarget: Int? = null,
    val hakimSelfUsed: Boolean = false,
    val seqatUsed: Boolean = false,
    val baqerShotUsed: Boolean = false,
    val baqerShieldUsed: Boolean = false,
    /** کسانی که در رأی اول به حد نصاب رسیده‌اند و دفاع می‌کنند. */
    val defendants: List<Int> = emptyList(),
    val step: NightStep = NightStep.COURT_AND_MIR,
    val night: NightChoice = NightChoice(),
    /** تاریخ‌نامه‌ی بازی برای مرور پایانی. */
    val history: List<String> = emptyList(),
    val startBread: Int = 3,
    /** خارج‌شدگان به ترتیب: «نوع|نام|نقش|روز»؛ نوع n شب، v رأی، d داوطلب، e اخراج راوی. */
    val fallen: List<String> = emptyList(),
    val hakimSaves: Int = 0,
    /** دلیل پایان بازی برای زیرتیتر خبرنامه. */
    val endReason: String = ""
)

/** تنظیمات بازی آخر؛ بین اجراها ذخیره می‌شود. */
data class Settings(
    val names: List<String> = emptyList(),
    val courtCount: Int = 3,
    val includeMirHashem: Boolean = false,
    /** default ، night2 ، night3 ، none یا آدرس (URI) فایل افزوده‌شده */
    val nightMusic: String = "default",
    val effects: Boolean = true,
    val musicVolume: Int = 90,
    val effectsVolume: Int = 70,
    val customSounds: List<String> = emptyList(),
    val bread: Int = 3
)
