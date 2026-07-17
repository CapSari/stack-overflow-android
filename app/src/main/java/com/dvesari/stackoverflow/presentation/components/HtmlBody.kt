package com.dvesari.stackoverflow.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dvesari.stackoverflow.presentation.components.htmlbody.ContentBlock
import com.dvesari.stackoverflow.presentation.components.htmlbody.HtmlBodyParser
import com.dvesari.stackoverflow.presentation.components.htmlbody.InlineStyle
import com.dvesari.stackoverflow.presentation.components.htmlbody.RichText
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme

@Composable
fun HtmlBody(
    html: String,
    modifier: Modifier = Modifier,
    fontSizeSp: Float = 15f
) {
    val blocks = remember(html) { HtmlBodyParser.parse(html) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is ContentBlock.Paragraph -> Text(
                    text = block.content.toAnnotatedString(),
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.4f).sp
                )
                is ContentBlock.CodeBlock -> CodeCard(code = block.code)
                is ContentBlock.Heading -> Text(
                    text = block.content.toAnnotatedString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                is ContentBlock.BulletList -> BulletList(block)
                is ContentBlock.Blockquote -> Blockquote(block.content)
                is ContentBlock.Image -> AsyncImage(
                    model = block.url,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CodeCard(code: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .horizontalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text(
            text = code,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            softWrap = false
        )
    }
}

@Composable
private fun BulletList(list: ContentBlock.BulletList) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        list.items.forEachIndexed { index, item ->
            Row {
                Text(
                    text = if (list.ordered) "${index + 1}." else "•",
                    modifier = Modifier.width(24.dp),
                    color = LocalContentColor.current.copy(alpha = 0.7f)
                )
                Text(text = item.toAnnotatedString())
            }
        }
    }
}

@Composable
private fun Blockquote(content: RichText) {
    Row {
        Box(
            modifier = Modifier
                .width(3.dp)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
        )
        Text(
            text = content.toAnnotatedString(),
            fontStyle = FontStyle.Italic,
            color = LocalContentColor.current.copy(alpha = 0.8f),
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

@Composable
private fun RichText.toAnnotatedString(): AnnotatedString {
    val linkColor = MaterialTheme.colorScheme.secondary
    val codeBackground = MaterialTheme.colorScheme.surfaceVariant

    return buildAnnotatedString {
        append(text)
        spans.forEach { span ->
            val style = when (span.style) {
                InlineStyle.BOLD -> SpanStyle(fontWeight = FontWeight.Bold)
                InlineStyle.ITALIC -> SpanStyle(fontStyle = FontStyle.Italic)
                InlineStyle.STRIKETHROUGH -> SpanStyle(textDecoration = TextDecoration.LineThrough)
                InlineStyle.INLINE_CODE -> SpanStyle(
                    fontFamily = FontFamily.Monospace,
                    background = codeBackground,
                    fontSize = 13.sp
                )
            }
            addStyle(style, span.start, span.end)
        }
        links.forEach { link ->
            addLink(
                LinkAnnotation.Url(
                    url = link.url,
                    styles = TextLinkStyles(
                        style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)
                    )
                ),
                link.start,
                link.end
            )
        }
    }
}

// region Previews

private const val PREVIEW_HTML = """
<p>In iOS 13 there is a new behaviour for modal view controller when being presented. Now it's
not fullscreen by <b>default</b> and when I try to slide down, the app just dismisses the
<code>ViewController</code> automatically.</p>
<p>Here's a simplified version of my code:</p>
<pre><code>class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NavigationTestTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FirstScreen(onButtonTap = { navController.navigate("Second") })
                }
            }
        }
    }
}</code></pre>
<p>The expected behaviour is:</p>
<ul>
<li>Display the FirstScreen on initial launch.</li>
<li>Navigate to SecondScreen when the button is tapped.</li>
</ul>
<blockquote>Any help would be appreciated. See <a href="https://developer.android.com">the docs</a> for reference.</blockquote>
"""

@Preview(name = "HTML body — with code (light)", showBackground = true, heightDp = 900)
@Composable
private fun HtmlBodyPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        HtmlBody(html = PREVIEW_HTML, modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "HTML body — with code (dark)", showBackground = true, heightDp = 900)
@Composable
private fun HtmlBodyDarkPreview() {
    StackOverflowSearchTheme(darkTheme = true) {
        HtmlBody(html = PREVIEW_HTML, modifier = Modifier.padding(16.dp))
    }
}

// endregion
