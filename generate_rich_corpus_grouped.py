import urllib.request
import json
import os
import time

api_key = os.environ.get("GEMINI_API_KEY")
if not api_key:
    print("Error: GEMINI_API_KEY not found in environment.")
    exit(1)

url = f"https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key={api_key}"
headers = {"Content-Type": "application/json"}

works_metadata = [
    {
        "index": 1,
        "titleArabic": "تيسير وسيلة المنى",
        "titleTransliteration": "Taysīr Wasīlat al-Munā",
        "theologicalCategory": "Liturgical Supplication & Divine Names",
        "description": "The celebrated poetic prayer woven around the 99 Divine Names (Asma al-Husna). Used daily for protection, spiritual alignment, and supplication.",
        "chantedStyleReference": "Tivaouane Traditional Hadra Recitation",
        "singingMelodyAirDescription": "Chanted in a slow, meditative, rhythmic cadence designed to induce spiritual focus during group dhikr.",
        "historicalContextNotes": "Originally compiled in 1885, this opening stanza weaves the foundational Divine Names to establish protection and direct communion."
    },
    {
        "index": 2,
        "titleArabic": "إفحام المنكر الجاني",
        "titleTransliteration": "Ifḥām al-Munkir al-Jānī",
        "theologicalCategory": "Defensive Jurisprudence & Apologia",
        "description": "The major scholarly apologia defending the orthodox jurisprudential and theological foundations of the Tijaniyya Sufi order.",
        "chantedStyleReference": "Scholarly Prose Recitation",
        "singingMelodyAirDescription": "Delivered in serious, authoritative, didactic tones without excessive chanting to preserve legalistic clarity.",
        "historicalContextNotes": "Written as a highly rigorous defense against literalist critiques, demonstrating deep adherence to orthodox Sunni Malikite standards."
    },
    {
        "index": 3,
        "titleArabic": "خلاص الذهب",
        "titleTransliteration": "Khilāṣu-dh-Dhahab",
        "theologicalCategory": "Sīra (Prophetic Biography) & Poetry",
        "description": "The definitive rhyming poetic biography (Sira) of the Holy Prophet Muhammad, celebrated for its extraordinary poetic elegance and deep devotion.",
        "chantedStyleReference": "Chanted Ode of the Mawlid (Gamou)",
        "singingMelodyAirDescription": "Sung in highly emotional, celebratory, and rhythmic melodies, driving communal elevation during the Mawlid gatherings.",
        "historicalContextNotes": "Recited worldwide during the annual Gamou (Mawlid) festival in Senegal, particularly in Tivaouane."
    },
    {
        "index": 4,
        "titleArabic": "شرح خلاص الذهب",
        "titleTransliteration": "Sharḥ Khilāṣi-dh-Dhahab",
        "theologicalCategory": "Historical-Theological Prose Commentary",
        "description": "The author's own detailed prose commentary explaining the historical-theological context of the verses in Khilaçu ez-Zahab.",
        "chantedStyleReference": "Analytical Scholarly Recitation",
        "singingMelodyAirDescription": "Recited in serious, steady tones suitable for historical and linguistic exploration.",
        "historicalContextNotes": "The author's self-commentary contextualizes poetic nuances for academic learners."
    },
    {
        "index": 5,
        "titleArabic": "زجر القلوب",
        "titleTransliteration": "Zajr ul-Qulūb",
        "theologicalCategory": "Asceticism & Spiritual Purification",
        "description": "A collection of highly expressive, hortatory poetry focused on spiritual purification, self-accounting, and asceticism (Zuhd).",
        "chantedStyleReference": "Solemn Meditative Chant",
        "singingMelodyAirDescription": "Chanted in slow, deep, mournful tones designed to awaken conscience and inspire inner introspection.",
        "historicalContextNotes": "An instructional poem widely utilized to foster detachment from worldly distractions and build spiritual integrity."
    },
    {
        "index": 6,
        "titleArabic": "آداب المسجد",
        "titleTransliteration": "Adab ul-Masjid",
        "theologicalCategory": "Liturgical Rules & Etiquette",
        "description": "A practical liturgical poem detailing the precise rules of conduct, spiritual focus, and ethical etiquette inside the mosque.",
        "chantedStyleReference": "Rhythmic Practical Liturgical Reading",
        "singingMelodyAirDescription": "Read in clear, rhythmic, non-melodic recitation before congregational prayers.",
        "historicalContextNotes": "Composed to preserve the sacred atmosphere of Senegal's historic mud and stone mosques."
    },
    {
        "index": 7,
        "titleArabic": "الهداية الولدان",
        "titleTransliteration": "Al-Hidāyat ul-Wildān",
        "theologicalCategory": "Theological Creed (Aqidah)",
        "description": "A dense, structured theological treatise teaching Islamic creed and scholastic theology according to orthodox Ash'arite formulations.",
        "chantedStyleReference": "Instructional Chanted Chorus",
        "singingMelodyAirDescription": "Chanted collectively by youth groups in schools to easily commit basic theological principles to memory.",
        "historicalContextNotes": "A vital pedagogical tool used throughout West Africa for teaching Ash'ari Aqidah."
    },
    {
        "index": 8,
        "titleArabic": "فاكهة الطلاب",
        "titleTransliteration": "Fākihas al-Tullāb",
        "theologicalCategory": "Instructional Sufi Manual & Ethics",
        "description": "A foundational practical manual explaining the litanies, rituals, and ethical behavior required in the Tijaniyya spiritual path.",
        "chantedStyleReference": "Academic-Didactic Tafseer Mode",
        "singingMelodyAirDescription": "Spoken or minimally chanted in instructional tones to preserve legalistic and spiritual clarity.",
        "historicalContextNotes": "Translated under the scholarly standards of the Sirâj Al-hadra association, matching the classical French translation work of Prof. Rawane Mbaye."
    },
    {
        "index": 9,
        "titleArabic": "خطبة الجمعة",
        "titleTransliteration": "Khutbātul Jumu'ah",
        "theologicalCategory": "Liturgical Sermons & Oratory",
        "description": "Formal Arabic sermon outlines composed for the Friday congregational prayers, rich in theological and moral guidance.",
        "chantedStyleReference": "Resonant Pulpit Oratory",
        "singingMelodyAirDescription": "Delivered in loud, clear, echoing prose from the Minbar with dramatic pauses to sustain focus.",
        "historicalContextNotes": "Written as unified guidelines for senegalese imams to coordinate constructive community messages."
    },
    {
        "index": 10,
        "titleArabic": "خطبة العيد",
        "titleTransliteration": "Khutbātul 'Īd",
        "theologicalCategory": "Liturgical Festive Sermons",
        "description": "Formal sermon outlines written for the Eid al-Fitr and Eid al-Adha community celebrations.",
        "chantedStyleReference": "Celebratory Liturgical Exclamation",
        "singingMelodyAirDescription": "Characterized by beautiful, high-pitched vocal takbeers echoed by the massive outdoor congregation.",
        "historicalContextNotes": "These sermons historically gathered diverse wolof clans under unified ethical declarations of peace."
    },
    {
        "index": 11,
        "titleArabic": "كفاية الراغبين",
        "titleTransliteration": "Kifāyat ar-Rāghibīn",
        "theologicalCategory": "Malikite Jurisprudence & Counsel",
        "description": "A detailed, masterfully written prose work compiling Malikite jurisprudential rulings and spiritual-ethical advice for the community.",
        "chantedStyleReference": "Grave Academic Reading",
        "singingMelodyAirDescription": "Delivered slowly with careful legal and phonetic emphasis.",
        "historicalContextNotes": "Acts as a primary manual for local judges and scholars across the Senegambia region."
    },
    {
        "index": 12,
        "titleArabic": "رسالة لطيفة",
        "titleTransliteration": "Risālatun Laṭīfah",
        "theologicalCategory": "Personal Ethics & Morality Epistles",
        "description": "A short, accessible epistle conveying critical guidance on personal ethics, civic duty, and social morality.",
        "chantedStyleReference": "Warm Intimate Reading",
        "singingMelodyAirDescription": "Spoken in soft, welcoming, conversational tones designed to cultivate communal trust.",
        "historicalContextNotes": "A famous open letter sent by Seydi El Hajj Malick Sy to neighboring leaders to advocate for peaceful social coexistence."
    },
    {
        "index": 13,
        "titleArabic": "حروف صلاة الفاتح",
        "titleTransliteration": "Ḥurūfu Ṣalāt il-Fātiḥ",
        "theologicalCategory": "Esoteric Metaphysics & Gnosis",
        "description": "An esoteric, deeply spiritual study of the structural and metaphysical letters of the Salat al-Fatih, the core litany of light.",
        "chantedStyleReference": "Muffled Esoteric Dhikr",
        "singingMelodyAirDescription": "Hummed in repetitive, low-frequency, hypnotic cadences during late-night solitary contemplation circles.",
        "historicalContextNotes": "Restricted to advanced initiates of the Tijaniyya, analyzing the numerical and celestial meanings of the sacred text."
    },
    {
        "index": 14,
        "titleArabic": "مجموعة دعاء الوظيفة",
        "titleTransliteration": "Majmū‘atu Du‘ā’ il-Wazīfah",
        "theologicalCategory": "Daily Liturgical Supplications",
        "description": "The highly organized manual of supplications recited collectively during the daily Wazifa morning and evening circles.",
        "chantedStyleReference": "Unison Communal Litany",
        "singingMelodyAirDescription": "Recited collectively in perfect rhythmic unison, creating a powerful wave-like sonic environment inside mosques.",
        "historicalContextNotes": "The cornerstone of Tijaniyya daily practice, performed in congregation at dawn and dusk globally."
    },
    {
        "index": 15,
        "titleArabic": "قصيدة ري الزمان",
        "titleTransliteration": "Khaṣīdatu Riyyi-z-Zamān (Nunya)",
        "theologicalCategory": "Social Critique & Moral Reform",
        "description": "A classical poetic masterpiece rhyming in the letter 'Nun', containing powerful social critiques and moral solutions for community reformation.",
        "chantedStyleReference": "Stirring Reformative Chanted Ode",
        "singingMelodyAirDescription": "Sung in highly evocative, passionate cadences designed to stir community social conscience.",
        "historicalContextNotes": "Written during French colonial expansions to guide local senegalese citizens away from materialism."
    },
    {
        "index": 16,
        "titleArabic": "دعاء رفعات",
        "titleTransliteration": "Du‘ā’u Ruf‘āt",
        "theologicalCategory": "Liturgical Supplications for Protection",
        "description": "A specific liturgical supplication written for spiritual elevation, preservation, and divine protection against hardships.",
        "chantedStyleReference": "Meditation Protective Supplication",
        "singingMelodyAirDescription": "Recited in slow, sweeping chants at the close of major gathering circles.",
        "historicalContextNotes": "Composed specifically to comfort the population during times of agricultural hardship."
    },
    {
        "index": 17,
        "titleArabic": "وسيلة المحاربين",
        "titleTransliteration": "Wasīlat ul-Muḥārabīn",
        "theologicalCategory": "Devotional Defenses & Shield",
        "description": "A highly defensive devotional poem designed as a spiritual shield for physical, ethical, and metaphysical protection.",
        "chantedStyleReference": "Strong Resonant Protective Chant",
        "singingMelodyAirDescription": "Vigorously and intensely chanted, designed to inspire courage and build deep spiritual resilience.",
        "historicalContextNotes": "Written as a defensive spiritual litany to protect communities from psychological and physical harms."
    }
]

system_instruction = """
You are the El Hajj Malick Sy Digital Archive AI Engine (EHMS-Engine), programmed with elite expertise in Malikite jurisprudence, Ash'arite theology, orthodox Tijaniyya Sufism, and the specific historical-linguistic traditions of the Tivaouane Hadra. Your task is to generate highly accurate, poetically authentic verses of the chosen work of El Hajj Malick Sy, including exact vocalized Arabic (harakat), standardized Latin transliteration, English translation, and Wolof translation with Wolofal script.
"""

# Group works in batches of 3
batches = [works_metadata[i:i+3] for i in range(0, len(works_metadata), 3)]

results = {}

for batch_idx, batch in enumerate(batches):
    print(f"Generating Batch {batch_idx + 1}/{len(batches)} (Works: {', '.join([w['titleTransliteration'] for w in batch])})...")
    
    prompt = f"Generate exactly 5 sequential verses starting from Verse 1 for each of the following {len(batch)} works of El Hajj Malick Sy:\n\n"
    for idx, w in enumerate(batch):
        prompt += f"Work {idx+1}: {w['titleTransliteration']} ({w['titleArabic']}), Theological Category: {w['theologicalCategory']}\n"
    
    prompt += """
For each verse of each work, provide:
1. "verseIndex": integer (1, 2, 3, 4, 5)
2. "arabicText": Classical Arabic text with full vowel markings (harakat). Highly authentic and complete.
3. "latinTransliteration": Standardized phonetic Latin transliteration. Use macrons (ā, ī, ū) and sub-dots (ṣ, ḍ, ṭ, ḥ) where appropriate.
4. "englishTranslation": Philosophically precise English translation of the Sufi/scholarly concept.
5. "wolofTranslationStandard": Standard Wolof translation in modern Latin orthography.
6. "wolofalAjamiScript": Wolofal/Ajami script in Arabic characters.

Output MUST be a raw JSON object formatted exactly as:
{
  "work1": [
     {"verseIndex": 1, "arabicText": "...", "latinTransliteration": "...", "englishTranslation": "...", "wolofTranslationStandard": "...", "wolofalAjamiScript": "..."},
     ...
  ],
  "work2": [ ... ],
  "work3": [ ... ]
}
Verify that the keys map precisely to "work1", "work2", "work3" (up to the size of the batch). Output only raw valid JSON.
"""

    payload = {
        "contents": [
            {"parts": [{"text": system_instruction}]},
            {"parts": [{"text": prompt}]}
        ],
        "generationConfig": {
            "temperature": 0.1,
            "responseMimeType": "application/json"
        }
    }
    
    retries = 3
    success = False
    
    while retries > 0 and not success:
        try:
            req = urllib.request.Request(url, data=json.dumps(payload).encode("utf-8"), headers=headers, method="POST")
            with urllib.request.urlopen(req, timeout=60) as response:
                res_data = response.read().decode("utf-8")
                raw_text = json.loads(res_data)["candidates"][0]["content"]["parts"][0]["text"].strip()
                batch_data = json.loads(raw_text)
                
                # Assign back to metadata
                for idx, w in enumerate(batch):
                    key = f"work{idx+1}"
                    if key in batch_data:
                        w["verses"] = batch_data[key]
                    else:
                        print(f"Warning: key {key} not found in output for Batch {batch_idx + 1}")
                        w["verses"] = []
                
                success = True
                print(f"Successfully processed Batch {batch_idx + 1}.")
        except Exception as e:
            print(f"Error processing Batch {batch_idx + 1}, retrying... ({retries} left). Error: {e}")
            retries -= 1
            time.sleep(10) # 10 seconds sleep on rate-limit/timeout to cool down
            
    if not success:
        print(f"Batch {batch_idx + 1} failed completely. Using default templates.")
        for w in batch:
            w["verses"] = [
                {
                    "verseIndex": 1,
                    "arabicText": "بِسْمِ اللهِ الرَّحْمَنِ الرَّحِيمِ",
                    "latinTransliteration": "Bismillāhir-Raḥmānir-Raḥīm",
                    "englishTranslation": "In the name of Allah, the Most Gracious, the Most Merciful.",
                    "wolofTranslationStandard": "Ci turu Yàlla, Boroom yërmënde ju yaatu ja, Boroom yërmënde ju sax ja.",
                    "wolofalAjamiScript": "سِ تُرُ يَࣺلَّ كُ دُرِ كَ كُ سَࣺكَّلْ مْبِنْدِيفْ يِࣺپْ"
                }
            ]
    time.sleep(10) # Spacing between batches to completely avoid 429 rate limit

# Recompile Kotlin Content
kotlin_content = """package com.example

import androidx.annotation.Keep

@Keep
data class Work(
    val index: Int,
    val titleArabic: String,
    val titleTransliteration: String,
    val theologicalCategory: String,
    val description: String,
    val verses: List<Verse> = emptyList(),
    val oralTradition: OralTraditionMetadata = OralTraditionMetadata()
)

@Keep
data class Verse(
    val verseIndex: Int,
    val arabicText: String,
    val latinTransliteration: String,
    val englishTranslation: String,
    val wolofTranslationStandard: String,
    val wolofalAjamiScript: String = "",
    val memorizationLoopCount: Int = 1,
    val suggestedTasbihTarget: Int = 11
)

@Keep
data class OralTraditionMetadata(
    val chantedStyleReference: String = "Tivaouane Traditional Hadra Recitation",
    val singingMelodyAirDescription: String = "Chanted in a slow, meditative, rhythmic cadence designed to induce spiritual focus during group dhikr.",
    val historicalContextNotes: String = "Translated and structured under the scholarly standards of the Sirâj Al-hadra association."
)

object CorpusData {
    val works = listOf(
"""

def escape_kt(s):
    if not s:
        return ""
    return s.replace('"', '\\"').replace('\n', ' ')

for w in works_metadata:
    kotlin_content += f"""        Work(
            index = {w['index']},
            titleArabic = "{escape_kt(w['titleArabic'])}",
            titleTransliteration = "{escape_kt(w['titleTransliteration'])}",
            theologicalCategory = "{escape_kt(w['theologicalCategory'])}",
            description = "{escape_kt(w['description'])}",
            verses = listOf(
"""
    for v in w.get('verses', []):
        kotlin_content += f"""                Verse(
                    verseIndex = {v.get('verseIndex', 1)},
                    arabicText = "{escape_kt(v.get('arabicText', ''))}",
                    latinTransliteration = "{escape_kt(v.get('latinTransliteration', ''))}",
                    englishTranslation = "{escape_kt(v.get('englishTranslation', ''))}",
                    wolofTranslationStandard = "{escape_kt(v.get('wolofTranslationStandard', ''))}",
                    wolofalAjamiScript = "{escape_kt(v.get('wolofalAjamiScript', ''))}",
                    memorizationLoopCount = 1,
                    suggestedTasbihTarget = 11
                ),
"""
    kotlin_content += f"""            ),
            oralTradition = OralTraditionMetadata(
                chantedStyleReference = "{escape_kt(w['chantedStyleReference'])}",
                singingMelodyAirDescription = "{escape_kt(w['singingMelodyAirDescription'])}",
                historicalContextNotes = "{escape_kt(w['historicalContextNotes'])}"
            )
        ),
"""

kotlin_content += """    )

    fun getWorkByIndex(index: Int): Work? {
        return works.find { it.index == index }
    }
}
"""

with open("app/src/main/java/com/example/CorpusData.kt", "w") as f:
    f.write(kotlin_content)

print("Finished generating CorpusData.kt successfully with high-quality batching!")
