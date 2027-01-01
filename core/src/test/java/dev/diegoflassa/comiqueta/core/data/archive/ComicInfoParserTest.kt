package dev.diegoflassa.comiqueta.core.data.archive

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.kxml2.io.KXmlParser

/** Pins the one ComicInfo.xml parser the library scan and the viewer now share (PLAN_45 C1). */
class ComicInfoParserTest {

    private fun parse(xml: String) = ComicInfoParser.parse(xml.toByteArray(Charsets.UTF_8), KXmlParser())

    @Test
    fun `reads the title for the viewer and the writer, volume, number and year for the library`() {
        val info = parse(
            """<?xml version="1.0" encoding="utf-8"?>
            <ComicInfo xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
              <Title>  O Quadrinho  </Title>
              <Series>ignored</Series>
              <Writer>Ana Autora</Writer>
              <Volume>2</Volume>
              <Number>7</Number>
              <Year>1999</Year>
            </ComicInfo>"""
        )

        assertThat(info).isEqualTo(ComicInfoMetadata("O Quadrinho", "Ana Autora", "2", "7", 1999))
    }

    @Test
    fun `Author fills the writer when Writer is absent`() {
        assertThat(parse("<ComicInfo><Author>Beto</Author></ComicInfo>").writer).isEqualTo("Beto")
    }

    @Test
    fun `a blank field and a year that is not a number are null`() {
        val info = parse("<ComicInfo><Title>   </Title><Year>MCMXCIX</Year></ComicInfo>")

        assertThat(info.title).isNull()
        assertThat(info.year).isNull()
    }

    @Test
    fun `a malformed file keeps what was read before the fault instead of throwing`() {
        val info = parse("<ComicInfo><Title>Antes</Title><Writer>Ana</Wri")

        assertThat(info.title).isEqualTo("Antes")
    }

    @Test
    fun `only YesAndRightToLeft says right to left, in any case and with space round it`() {
        fun manga(value: String) = parse("<ComicInfo><Manga>$value</Manga></ComicInfo>")

        // The schema's four values (conductor/references/ComicInfo.xsd), blanks, and a word it does not have
        listOf("YesAndRightToLeft", " yesandrighttoleft ", "YESANDRIGHTTOLEFT").forEach {
            assertWithMessage(it).that(manga(it).isRightToLeft).isTrue()
        }
        listOf("Unknown", "No", "Yes", "", "  ", "RightToLeft").forEach {
            assertWithMessage(it).that(manga(it).isRightToLeft).isFalse()
        }
        assertThat(parse("<ComicInfo><Title>Akira</Title></ComicInfo>").isRightToLeft).isFalse()
    }

    @Test
    fun `only ComicInfo xml at the archive root is the file, in any case`() {
        assertThat(ComicInfoParser.isComicInfo("comicinfo.XML")).isTrue()
        assertThat(ComicInfoParser.isComicInfo("extras/ComicInfo.xml")).isFalse()
        assertThat(ComicInfoParser.isComicInfo(null)).isFalse()
    }
}
