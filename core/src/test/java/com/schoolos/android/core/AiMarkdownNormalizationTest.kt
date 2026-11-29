package com.schoolos.android.core

import com.schoolos.android.core.designsystem.normalizeAiTypographyAndMath
import com.schoolos.android.core.designsystem.normalizeMarkdownContent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiMarkdownNormalizationTest {
    @Test
    fun normalizesCurriculumTyposLatexAndTableBreaks() {
        val raw = """
            # NASKAH CAPAI PEMBELAJARAN (CP)

            | Elemen | Deskripsi |
            | :--- | :--- |
            | Indikator | 1. Tanda < , > , atau = .<br>2. Penjumlahan bertahap. |

            ## 4. SKELETASI SKEMA PEMBELAJARAN
            Gurunya: Siapkan alat rumpun nilai di LMS SchoolOS.

            ## 5. ASSESMEN FORMATIF
            Pilih: 4.899 \dots 4.989 dan hitung ${'$'}2.345 + 4.567 = ...${'$'}

            📚**Sumber:** Kurikulum Merdeka
            RENCANA PELaksanaan PEMBELAJARAN (RPP)
            Guru memeriksa aktifasi modul, menyalurkan motivasi, dan memberi masalah kata (story problem).
            Tata Tertib Analisis Selanjutnya: Akselerasi Edu Al
            Unsur (tema, plot/plot) dan pemahaman terhadap intrinsik teks fiksi.
            "Guru menampilkan gambar cerita pendek.
            ## Asesmen ( selama proses pembelajaran)
            - 0: belum dapat mengidentifikasi unsur manapun.
            Mengecek ketataman hati, membaca dengan seksama, karakter (penyanyi cerita), kosa kata, bantu buku gambar, Praktek Terbimbing, dan Ujian Capai.
            Unsur (tokoh, intrigue) dengan bantuans visual untuk memahami vocab kunci; Membuat Collage; Capaian Pembelajaran CP Tercapai.

            📚 **Sumber:**
            📚 **Sumber:** Kurikulum Merdeka.

            *Catatan: Semua komponen di atas telah diverifikasi konsisten. Tag `<br>` terhindar dari format ini.*
        """.trimIndent()

        val cleaned = normalizeAiTypographyAndMath(raw)
        assertTrue(cleaned.contains("CAPAIAN PEMBELAJARAN (CP)"))
        assertTrue(cleaned.contains("KERANGKA SKEMA PEMBELAJARAN"))
        assertTrue(cleaned.contains("Guru: Siapkan alat bantu nilai tempat di LMS Akselerasi Edu."))
        assertTrue(cleaned.contains("5. ASESMEN FORMATIF"))
        assertTrue(cleaned.contains("4.899 ... 4.989"))
        assertTrue(cleaned.contains("2.345 + 4.567 = ..."))
        assertTrue(cleaned.contains("📚 **Sumber:** Kurikulum Merdeka"))
        assertTrue(cleaned.contains("RENCANA PELAKSANAAN PEMBELAJARAN (RPP)"))
        assertTrue(cleaned.contains("aktivasi modul, menumbuhkan motivasi, dan memberi soal cerita."))
        assertTrue(cleaned.contains("Tindak Lanjut Analisis Selanjutnya: Akselerasi Edu AI"))
        assertTrue(cleaned.contains("(tema, plot/alur)"))
        assertTrue(cleaned.contains("terhadap unsur intrinsik teks fiksi."))
        assertTrue(cleaned.contains("Asesmen (selama proses pembelajaran)"))
        assertTrue(cleaned.contains("- 0: Belum dapat mengidentifikasi unsur mana pun."))
        assertTrue(
            cleaned.contains(
                "Mengecek kesiapan belajar, membaca dengan saksama, karakter (tokoh cerita), kosakata, bantuan buku gambar, Praktik Terbimbing, dan Ujian Capaian."
            )
        )
        assertTrue(
            cleaned.contains(
                "Unsur (tokoh, konflik) dengan bantuan visual untuk memahami kosakata kunci; Membuat kolase; Capaian Pembelajaran (CP) Tercapai."
            )
        )
        assertFalse(cleaned.contains("Semua komponen di atas telah diverifikasi"))
        assertFalse(cleaned.contains("📚 **Sumber:**\n📚 **Sumber:**"))
        assertFalse(cleaned.contains("\"Guru menampilkan"))
        assertFalse(cleaned.contains("\\dots"))
        assertFalse(cleaned.contains("LMS SchoolOS"))
        assertFalse(cleaned.contains("PELaksanaan"))

        val md = normalizeMarkdownContent(raw)
        assertTrue(md.contains("<br>"))
    }
}
