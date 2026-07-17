package com.dvesari.stackoverflow.presentation.components.htmlbody

data class InlineSpan(val start: Int, val end: Int, val style: InlineStyle)

enum class InlineStyle { BOLD, ITALIC, INLINE_CODE, STRIKETHROUGH }

data class LinkSpan(val start: Int, val end: Int, val url: String)

data class RichText(
    val text: String,
    val spans: List<InlineSpan> = emptyList(),
    val links: List<LinkSpan> = emptyList()
)

sealed interface ContentBlock {
    data class Paragraph(val content: RichText) : ContentBlock
    data class CodeBlock(val code: String) : ContentBlock
    data class BulletList(val items: List<RichText>, val ordered: Boolean) : ContentBlock
    data class Heading(val content: RichText, val level: Int) : ContentBlock
    data class Blockquote(val content: RichText) : ContentBlock
    data class Image(val url: String) : ContentBlock
}
