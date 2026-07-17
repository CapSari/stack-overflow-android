package com.dvesari.stackoverflow.presentation.components.htmlbody

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode

object HtmlBodyParser {

    fun parse(html: String): List<ContentBlock> {
        if (html.isBlank()) return emptyList()

        val body = Jsoup.parseBodyFragment(html).body()
        return body.children().mapNotNull { element -> parseBlock(element) }
    }

    private fun parseBlock(element: Element): ContentBlock? {
        return when (element.tagName().lowercase()) {
            "pre" -> {
                val code = element.selectFirst("code") ?: element
                ContentBlock.CodeBlock(code.wholeText().trim('\n'))
            }
            "h1", "h2", "h3", "h4", "h5", "h6" -> ContentBlock.Heading(
                content = extractRichText(element),
                level = element.tagName().substring(1).toInt()
            )
            "ul", "ol" -> ContentBlock.BulletList(
                items = element.children()
                    .filter { it.tagName().equals("li", ignoreCase = true) }
                    .map { extractRichText(it) },
                ordered = element.tagName().equals("ol", ignoreCase = true)
            )
            "blockquote" -> ContentBlock.Blockquote(extractRichText(element))
            "img" -> element.attr("src").takeIf { it.isNotBlank() }?.let { ContentBlock.Image(it) }
            "hr" -> null
            else -> {
                val richText = extractRichText(element)
                if (richText.text.isBlank()) null else ContentBlock.Paragraph(richText)
            }
        }
    }

    private fun extractRichText(root: Element): RichText {
        val text = StringBuilder()
        val spans = mutableListOf<InlineSpan>()
        val links = mutableListOf<LinkSpan>()

        fun visit(node: Node, activeStyles: Set<InlineStyle>, activeLink: String?) {
            when (node) {
                is TextNode -> {
                    val value = node.text()
                    if (value.isNotEmpty()) {
                        val start = text.length
                        text.append(value)
                        val end = text.length
                        activeStyles.forEach { style -> spans += InlineSpan(start, end, style) }
                        activeLink?.let { links += LinkSpan(start, end, it) }
                    }
                }
                is Element -> {
                    when (node.tagName().lowercase()) {
                        "br" -> text.append("\n")
                        else -> {
                            val newStyles = activeStyles + inlineStyleFor(node.tagName())
                            val newLink = if (node.tagName().equals("a", ignoreCase = true)) {
                                node.attr("href").takeIf { it.isNotBlank() } ?: activeLink
                            } else {
                                activeLink
                            }
                            node.childNodes().forEach { visit(it, newStyles, newLink) }
                        }
                    }
                }
            }
        }

        root.childNodes().forEach { visit(it, emptySet(), null) }
        return RichText(text = text.toString().trim(), spans = spans, links = links)
    }

    private fun inlineStyleFor(tagName: String): Set<InlineStyle> = when (tagName.lowercase()) {
        "b", "strong" -> setOf(InlineStyle.BOLD)
        "i", "em" -> setOf(InlineStyle.ITALIC)
        "code" -> setOf(InlineStyle.INLINE_CODE)
        "s", "strike", "del" -> setOf(InlineStyle.STRIKETHROUGH)
        else -> emptySet()
    }
}
