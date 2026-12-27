package com.a1h2m3ed.minbar

import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class Lecture(
    val id: String,
    val title: String,
    val text: String,
    val audioUrl: String = ""
)

data class Scholar(
    val id: String,
    val name: String,
    val era: String,
    val bio: String,
    val lectures: List<Lecture>
)

data class Catalog(
    val version: Int = 1,
    val scholars: List<Scholar>
)

object SampleCatalog {
    val default = Catalog(
        version = 1,
        scholars = listOf(
            Scholar(
                id = "shaarawi",
                name = "محمد متولي الشعراوي",
                era = "1911 – 1998م",
                bio = "إمام ومفسر مصري، عُرف بأسلوبه البسيط والعميق في خواطر القرآن الكريم وله دروس وخطب واسعة الانتشار.",
                lectures = listOf(
                    Lecture("sh-1", "1. خاطرة الهداية وأثرها في النفس", "الهداية نور يطمئن به القلب ويستقيم عليه السلوك."),
                    Lecture("sh-2", "2. التوكل على الله لا التواكل", "الأخذ بالأسباب فرض، والاعتماد على مسبب الأسباب توكل.")
                )
            ),
            Scholar(
                id = "samir",
                name = "سمير مصطفى",
                era = "معاصر",
                bio = "عالم أزهري وداعية يركز في خطبه على تزكية النفس وبناء الأسرة وفهم مقاصد الشريعة.",
                lectures = listOf(
                    Lecture("sm-1", "1. بناء السكينة في البيوت", "البيوت تُبنى بالرحمة وحسن الاستماع والتغافل.")
                )
            ),
            Scholar(
                id = "ali-gomaa",
                name = "علي جمعة",
                era = "مواليد 1952م",
                bio = "فقيه وعالم أزهري ومفتٍ سابق للديار المصرية، له مجالس علمية في أصول الفقه والسلوك.",
                lectures = listOf(
                    Lecture("ag-1", "1. قيمة العلم والعمل به", "العلم إذا اقترن بالخشية صار نوراً يهدي صاحبه.")
                )
            ),
            Scholar(
                id = "hassan",
                name = "محمد حسان",
                era = "معاصر",
                bio = "داعية إسلامي مصري اشتهر بخطب الجمعة والسلاسل التربوية حول الإخلاص والعمل الصالح.",
                lectures = listOf(
                    Lecture("mh-1", "1. الإخلاص ميزان الأعمال", "الإخلاص هو روح العبادة وسر قبولها.")
                )
            ),
            Scholar(
                id = "mostafa-hosny",
                name = "مصطفى حسني",
                era = "معاصر",
                bio = "داعية ومقدم برامج تربوية يركز على بناء الشخصية وتزكية الروح في الواقع المعاصر.",
                lectures = listOf(
                    Lecture("mh-2", "1. السعي وراء المعنى", "قيمة الإنسان بما يضيفه من أثر طيب في حياة غيره.")
                )
            ),
            Scholar(
                id = "abdel-kafy",
                name = "عمر عبد الكافي",
                era = "معاصر",
                bio = "داعية وعالم إسلامي معروف بأسلوبه الوجداني في الخطب والدروس والسير النبوية.",
                lectures = listOf(
                    Lecture("ak-1", "1. طمأنينة القلب بالذكر", "الذكر يربط القلب بالله في السراء والضراء.")
                )
            )
        )
    )
}

class CatalogRepository(context: Context) {
    private val prefs = context.getSharedPreferences("minbar_prefs", Context.MODE_PRIVATE)
    private val keyJson = "catalog_json_v1"

    fun loadLocalCatalog(): Catalog {
        val raw = prefs.getString(keyJson, null) ?: return SampleCatalog.default
        return runCatching { parseCatalog(raw) }.getOrElse { SampleCatalog.default }
    }

    fun saveLocalCatalog(rawJson: String) {
        prefs.edit().putString(keyJson, rawJson).apply()
    }

    suspend fun syncFromUrl(url: String): Result<Catalog> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                requestMethod = "GET"
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val catalog = parseCatalog(body)
            saveLocalCatalog(body)
            catalog
        }
    }

    private fun parseCatalog(raw: String): Catalog {
        val root = JSONObject(raw)
        val version = root.optInt("version", 1)
        val scholarsArr = root.optJSONArray("scholars") ?: JSONArray()
        val scholars = buildList {
            for (i in 0 until scholarsArr.length()) {
                val s = scholarsArr.getJSONObject(i)
                val lecArr = s.optJSONArray("lectures") ?: JSONArray()
                val lectures = buildList {
                    for (j in 0 until lecArr.length()) {
                        val l = lecArr.getJSONObject(j)
                        add(
                            Lecture(
                                id = l.optString("id", "lec-$i-$j"),
                                title = l.optString("title", ""),
                                text = l.optString("text", ""),
                                audioUrl = l.optString("audioUrl", "")
                            )
                        )
                    }
                }
                add(
                    Scholar(
                        id = s.optString("id", "scholar-$i"),
                        name = s.optString("name", ""),
                        era = s.optString("era", ""),
                        bio = s.optString("bio", ""),
                        lectures = lectures
                    )
                )
            }
        }
        return Catalog(version = version, scholars = scholars)
    }
}

private enum class Screen { SPLASH, MENU, BIOS, LECTURES }

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("ar")
            }
        }

        val repo = CatalogRepository(this)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MinbarApp(
                    repo = repo,
                    onPlayLecture = { lecture -> playLecture(lecture) },
                    onStopAudio = { stopAudio() }
                )
            }
        }
    }

    private fun playLecture(lecture: Lecture) {
        stopAudio()
        if (lecture.audioUrl.isNotBlank()) {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(lecture.audioUrl)
                setOnPreparedListener { start() }
                prepareAsync()
            }
        } else {
            tts?.speak(lecture.text, TextToSpeech.QUEUE_FLUSH, null, lecture.id)
        }
    }

    private fun stopAudio() {
        mediaPlayer?.runCatching {
            stop()
            release()
        }
        mediaPlayer = null
        tts?.stop()
    }

    override fun onDestroy() {
        stopAudio()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun MenuRow(
    number: String,
    label: String,
    surfaceColor: Color,
    goldColor: Color,
    onClick: () -> Unit
) {
    Surface(
        color = surfaceColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, goldColor.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .background(goldColor.copy(alpha = 0.18f), CircleShape)
            ) {
                Text(number, color = goldColor, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MinbarApp(
    repo: CatalogRepository,
    onPlayLecture: (Lecture) -> Unit,
    onStopAudio: () -> Unit
) {
    val bgColor = Color(0xFF0F241D)
    val surfaceColor = Color(0xFF163329)
    val goldColor = Color(0xFFD4A84F)
    val otaUrl = "" // ضع رابط catalog.json المباشر هنا لتفعيل التحديث عن بُعد

    val scope = rememberCoroutineScope()
    var catalog by remember { mutableStateOf(repo.loadLocalCatalog()) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    var screen by remember { mutableStateOf(Screen.SPLASH) }
    var selectedBio by remember { mutableStateOf<Scholar?>(null) }
    var selectedScholarLectures by remember { mutableStateOf<Scholar?>(null) }
    var activeLectureTitle by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgColor)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("منبر البيان", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Surface(
                    color = goldColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, goldColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        "A1H2M3ED",
                        color = goldColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        },
        bottomBar = {
            if (activeLectureTitle != null) {
                Surface(color = Color(0xFF0A1713)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(activeLectureTitle!!, color = Color.White, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {
                            onStopAudio()
                            activeLectureTitle = null
                        }) {
                            Text("إيقاف", color = goldColor)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when (screen) {
                Screen.SPLASH -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF1F493B), Color(0xFF0B1C16))),
                                RoundedCornerShape(24.dp)
                            )
                            .padding(24.dp)
                    ) {
                        Text(
                            "﴿ وَذَكِّرْ فَإِنَّ الذِّكْرَىٰ تَنفَعُ الْمُؤْمِنِينَ ﴾",
                            color = goldColor.copy(alpha = 0.18f),
                            fontSize = 24.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.Center)
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 24.dp)
                        ) {
                            Text("منبر البيان", color = goldColor, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "تطبيق لسيرة المشايخ وخطبهم صوتاً وكتابةً مع دعم التحديث عبر الإنترنت.",
                                color = Color(0xFFC4D6CE),
                                textAlign = TextAlign.Center
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp)
                                .size(110.dp)
                                .background(goldColor, CircleShape)
                                .clickable { screen = Screen.MENU }
                        ) {
                            Text("ابدأ", color = Color(0xFF13221C), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                Screen.MENU -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("القائمة", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            TextButton(onClick = {
                                if (otaUrl.isBlank()) {
                                    statusMessage = "أضف رابط catalog.json في otaUrl للمزامنة."
                                } else {
                                    scope.launch {
                                        repo.syncFromUrl(otaUrl)
                                            .onSuccess {
                                                catalog = it
                                                statusMessage = "تم التحديث إلى النسخة ${it.version}."
                                            }
                                            .onFailure {
                                                statusMessage = "تعذر التحديث؛ يتم عرض النسخة المحلية."
                                            }
                                    }
                                }
                            }) {
                                Text("تحديث OTA", color = goldColor)
                            }
                        }
                        statusMessage?.let {
                            Text(it, color = Color(0xFFC4D6CE), fontSize = 13.sp)
                        }
                        MenuRow("1", "سيرة المشايخ", surfaceColor, goldColor) {
                            selectedBio = null
                            screen = Screen.BIOS
                        }
                        MenuRow("2", "المشايخ", surfaceColor, goldColor) {
                            selectedScholarLectures = null
                            screen = Screen.LECTURES
                        }
                    }
                }

                Screen.BIOS -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("1. سيرة المشايخ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { screen = Screen.MENU }) { Text("رجوع", color = goldColor) }
                            }
                        }
                        itemsIndexed(catalog.scholars) { index, scholar ->
                            MenuRow("${index + 1}", scholar.name, surfaceColor, goldColor) {
                                selectedBio = scholar
                            }
                        }
                        selectedBio?.let { bioScholar ->
                            item {
                                Surface(
                                    color = surfaceColor,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(bioScholar.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        Text(bioScholar.era, color = goldColor, fontSize = 13.sp)
                                        Spacer(Modifier.height(8.dp))
                                        Text(bioScholar.bio, color = Color(0xFFD6E4DD))
                                    }
                                }
                            }
                        }
                    }
                }

                Screen.LECTURES -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("2. المشايخ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { screen = Screen.MENU }) { Text("رجوع", color = goldColor) }
                            }
                        }
                        itemsIndexed(catalog.scholars) { index, scholar ->
                            MenuRow("${index + 1}", scholar.name, surfaceColor, goldColor) {
                                selectedScholarLectures = scholar
                            }
                        }
                        selectedScholarLectures?.let { scholar ->
                            item {
                                Text(
                                    "خطب ودروس: ${scholar.name}",
                                    color = goldColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                            itemsIndexed(scholar.lectures) { _, lec ->
                                Surface(
                                    color = surfaceColor,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(lec.title, color = Color.White, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(6.dp))
                                        Text(lec.text, color = Color(0xFFD6E4DD), fontSize = 13.sp)
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            TextButton(onClick = {
                                                onPlayLecture(lec)
                                                activeLectureTitle = lec.title
                                            }) {
                                                Text("تشغيل", color = goldColor, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
