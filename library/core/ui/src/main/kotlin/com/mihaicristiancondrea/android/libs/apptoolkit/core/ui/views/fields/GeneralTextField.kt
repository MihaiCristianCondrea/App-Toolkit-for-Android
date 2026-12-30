/*
 * Copyright (©) 2026 Mihai-Cristian Condrea
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.fields

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toTextFieldValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.GeneralTextFieldSkin
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.markdown.MarkdownFormatAction
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.fields.GeneralTextFieldMarkdown
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.fields.GeneralTextFieldStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.fields.generalTextFieldColors
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.fields.isOutlined
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.fields.rememberFieldTransformation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.fields.rememberGeneralTextFieldSkin
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.fields.markdown.MarkdownFormattingBar
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.logFocusGain

/**
 * The toolkit's text field: a Material field with the toolkit's grouped styling, icon slot and
 * Markdown authoring available as options rather than as separate components.
 *
 * It is the input counterpart of `GeneralButton`: one entry point, native defaults, and every
 * variation reachable through a parameter. The defaults render exactly the Material filled field.
 *
 * [errorText] both marks the field as errored and replaces [supportingText] beneath it, so the
 * message and the state cannot drift apart. Pass [isError] on its own to mark the state without a
 * message.
 *
 * [GeneralTextFieldStyle.Search] draws the Material search input instead, for a field that filters
 * what is behind it as it is typed. It leads with a search icon unless [leadingIcon] names another,
 * and the parameters describing a form field do not apply to it; see the style's own documentation.
 *
 * [markdown] is what makes this field a Markdown editor: [GeneralTextFieldMarkdown.Highlight] styles
 * the syntax as it is typed, and [GeneralTextFieldMarkdown.Editor] adds the formatting bar under the
 * field. Both replace [visualTransformation], because the field draws the Markdown source itself.
 * The bar edits that source and moves the caret, which is why this overload keeps the selection of
 * its own: the caller owns the text, the field owns the caret. Where a caller needs the caret too,
 * the [TextFieldValue] overload hands both over.
 *
 * [ga4Event] is logged once each time the field gains focus, which is the moment a person starts
 * writing in it; a field is not a button, so there is no per-keystroke event.
 *
 * @param value Text the field shows.
 * @param onValueChange Receives every edit, from typing and from the formatting bar alike.
 * @param modifier The [Modifier] applied to the field, or to the field and its bar together. The
 *   field fills the width it is given either way.
 * @param style Visual treatment; see [GeneralTextFieldStyle].
 * @param enabled Whether the field accepts input.
 * @param readOnly Whether the text can be selected and copied but not edited.
 * @param label Floating label. A field inside a group usually leaves this null, because the label
 *   reserves height whether or not it is showing, and states itself through [placeholder] instead.
 * @param placeholder Shown while the field is empty.
 * @param supportingText Line below the field, replaced by [errorText] while there is an error.
 * @param errorText Message describing the error; non-null also marks the field as errored.
 * @param isError Whether the field is in its error state. Defaults to whether [errorText] is set.
 * @param leadingIcon Icon before the text. In a group without labels it is what names the field for
 *   screen readers, so give it a [leadingIconContentDescription].
 * @param leadingIconContentDescription Accessibility description of [leadingIcon].
 * @param trailingIcon Icon after the text. With [onTrailingIconClick] it becomes a button.
 * @param trailingIconContentDescription Accessibility description of [trailingIcon].
 * @param onTrailingIconClick Action of the trailing icon, such as clearing the field.
 * @param trailingContent Replaces the whole trailing slot with a row of your own, for a field that
 *   ends in more than one action, such as a search box carrying both a filter and a clear button. It
 *   supersedes [trailingIcon].
 * @param onSearch Called by [GeneralTextFieldStyle.Search] when the keyboard's search action is
 *   used. The field always drops focus first, so a filter that already applied itself as it was
 *   typed needs nothing here.
 * @param singleLine Whether the field refuses line breaks and scrolls horizontally.
 * @param minLines Rows the field is at least as tall as.
 * @param maxLines Rows the field grows to before it scrolls its own content.
 * @param keyboardOptions Keyboard type, capitalization and IME action.
 * @param keyboardActions What the IME action does.
 * @param visualTransformation Applied to plain fields only; [markdown] replaces it.
 * @param textStyle Typography of the text itself. Search placeholders use the same style so the
 *   typography stays consistent before and after typing begins.
 * @param markdown Markdown support; see [GeneralTextFieldMarkdown].
 * @param onMarkdownFormat Reports which formatting action was used, for hosts that log them.
 * @param shape Overrides the resting shape of the field. For [GeneralTextFieldStyle.Grouped], pass
 *   a [CornerBasedShape] (such as a segmented shape or custom [RoundedCornerShape]) so a Markdown
 *   formatting bar takes over its lower corners.
 * @param colors Overrides the colors of the field.
 * @param ga4Event Optional GA4 event data, logged when the field gains focus.
 */
@Suppress("DEPRECATION")
@Composable
fun GeneralTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    style: GeneralTextFieldStyle = GeneralTextFieldStyle.Filled,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    errorText: String? = null,
    isError: Boolean = errorText != null,
    leadingIcon: IconSource? = null,
    leadingIconContentDescription: String? = null,
    trailingIcon: IconSource? = null,
    trailingIconContentDescription: String? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    onSearch: ((String) -> Unit)? = null,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    textStyle: TextStyle = LocalTextStyle.current,
    markdown: GeneralTextFieldMarkdown = GeneralTextFieldMarkdown.None,
    onMarkdownFormat: (MarkdownFormatAction) -> Unit = {},
    shape: Shape? = null,
    colors: TextFieldColors? = null,
    ga4Event: Ga4EventData? = null,
) {
    if (style == GeneralTextFieldStyle.Search) {
        val slots = GeneralTextFieldSlots(
            label = null,
            placeholder = placeholder,
            supportingText = null,
            leadingIcon = leadingIcon ?: SearchLeadingIcon,
            leadingIconContentDescription = leadingIconContentDescription,
            trailingIcon = trailingIcon,
            trailingIconContentDescription = trailingIconContentDescription,
            onTrailingIconClick = onTrailingIconClick,
            trailingContent = trailingContent,
        )
        GeneralSearchField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier
                .fillMaxWidth()
                .logFocusGain(ga4Event = ga4Event),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle,
            placeholder = slots.placeholder(textStyle = textStyle),
            leadingIcon = slots.leadingIcon(),
            trailingIcon = slots.trailingIcon(),
            shape = shape,
            colors = colors,
            onSearch = onSearch,
        )
        return
    }

    if (markdown == GeneralTextFieldMarkdown.Editor) {
        var fieldValue: TextFieldValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
            mutableStateOf(
                value = TextFieldValue(text = value, selection = TextRange(index = value.length)),
            )
        }

        LaunchedEffect(value) {
            if (value != fieldValue.text) {
                fieldValue = fieldValue.copy(
                    text = value,
                    selection = TextRange(index = value.length),
                )
            }
        }

        GeneralTextField(
            value = fieldValue,
            onValueChange = { updated ->
                val textChanged: Boolean = updated.text != fieldValue.text
                fieldValue = updated
                if (textChanged) onValueChange(updated.text)
            },
            modifier = modifier,
            style = style,
            enabled = enabled,
            readOnly = readOnly,
            label = label,
            placeholder = placeholder,
            supportingText = supportingText,
            errorText = errorText,
            isError = isError,
            leadingIcon = leadingIcon,
            leadingIconContentDescription = leadingIconContentDescription,
            trailingIcon = trailingIcon,
            trailingIconContentDescription = trailingIconContentDescription,
            onTrailingIconClick = onTrailingIconClick,
            trailingContent = trailingContent,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            textStyle = textStyle,
            markdown = markdown,
            onMarkdownFormat = onMarkdownFormat,
            shape = shape,
            colors = colors,
            ga4Event = ga4Event,
        )
        return
    }

    val skin: GeneralTextFieldSkin = rememberGeneralTextFieldSkin(
        style = style,
        hasFormattingBar = false,
        shapeOverride = shape,
    )
    val slots = GeneralTextFieldSlots(
        label = label,
        placeholder = placeholder,
        supportingText = errorText ?: supportingText,
        leadingIcon = leadingIcon ?: SearchLeadingIcon.takeIf {
            style == GeneralTextFieldStyle.SearchOutlined
        },
        leadingIconContentDescription = leadingIconContentDescription,
        trailingIcon = trailingIcon,
        trailingIconContentDescription = trailingIconContentDescription,
        onTrailingIconClick = onTrailingIconClick,
        trailingContent = trailingContent,
    )
    val fieldColors: TextFieldColors = colors ?: generalTextFieldColors(style = style)
    val fieldModifier: Modifier = Modifier
        .fillMaxWidth()
        .logFocusGain(ga4Event = ga4Event)
    val transformation: VisualTransformation = rememberFieldTransformation(
        markdown = markdown,
        visualTransformation = visualTransformation,
    )

    if (style.isOutlined()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.then(fieldModifier),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle,
            label = slots.label(),
            placeholder = slots.placeholder(),
            leadingIcon = slots.leadingIcon(),
            trailingIcon = slots.trailingIcon(),
            supportingText = slots.supportingText(),
            isError = isError,
            visualTransformation = transformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            shape = skin.fieldShape,
            colors = fieldColors,
        )
        return
    }

    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.then(fieldModifier),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = slots.label(),
        placeholder = slots.placeholder(),
        leadingIcon = slots.leadingIcon(),
        trailingIcon = slots.trailingIcon(),
        supportingText = slots.supportingText(),
        isError = isError,
        visualTransformation = transformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        shape = skin.fieldShape,
        colors = fieldColors,
    )
}

/**
 * [TextFieldValue] variant, for callers that own the caret as well as the text.
 *
 * A Markdown editor needs exactly this, because its formatting actions place the caret between the
 * markers they insert. Take this overload when the caret is part of the state a screen restores, and
 * the [String] one otherwise.
 *
 * Every parameter behaves as it does on the [String] overload, except that
 * [GeneralTextFieldStyle.Search] is rejected: the Material search input owns its own text state, so
 * there is no caret for this overload to hand over.
 */
@Suppress("DEPRECATION")
@Composable
fun GeneralTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    style: GeneralTextFieldStyle = GeneralTextFieldStyle.Filled,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    errorText: String? = null,
    isError: Boolean = errorText != null,
    leadingIcon: IconSource? = null,
    leadingIconContentDescription: String? = null,
    trailingIcon: IconSource? = null,
    trailingIconContentDescription: String? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    textStyle: TextStyle = LocalTextStyle.current,
    markdown: GeneralTextFieldMarkdown = GeneralTextFieldMarkdown.None,
    onMarkdownFormat: (MarkdownFormatAction) -> Unit = {},
    shape: Shape? = null,
    colors: TextFieldColors? = null,
    ga4Event: Ga4EventData? = null,
) {
    require(style != GeneralTextFieldStyle.Search) {
        "The search style owns its own text state; take the String overload of GeneralTextField."
    }
    val hasFormattingBar: Boolean = markdown == GeneralTextFieldMarkdown.Editor
    val skin: GeneralTextFieldSkin = rememberGeneralTextFieldSkin(
        style = style,
        hasFormattingBar = hasFormattingBar,
        shapeOverride = shape,
    )
    val slots = GeneralTextFieldSlots(
        label = label,
        placeholder = placeholder,
        supportingText = errorText ?: supportingText,
        leadingIcon = leadingIcon ?: SearchLeadingIcon.takeIf {
            style == GeneralTextFieldStyle.SearchOutlined
        },
        leadingIconContentDescription = leadingIconContentDescription,
        trailingIcon = trailingIcon,
        trailingIconContentDescription = trailingIconContentDescription,
        onTrailingIconClick = onTrailingIconClick,
        trailingContent = trailingContent,
    )
    val fieldColors: TextFieldColors = colors ?: generalTextFieldColors(style = style)
    val fieldModifier: Modifier = Modifier
        .fillMaxWidth()
        .logFocusGain(ga4Event = ga4Event)
    val transformation: VisualTransformation = rememberFieldTransformation(
        markdown = markdown,
        visualTransformation = visualTransformation,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraTiny),
    ) {
        if (style.isOutlined()) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = fieldModifier,
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = slots.label(),
                placeholder = slots.placeholder(),
                leadingIcon = slots.leadingIcon(),
                trailingIcon = slots.trailingIcon(),
                supportingText = slots.supportingText(),
                isError = isError,
                visualTransformation = transformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                shape = skin.fieldShape,
                colors = fieldColors,
            )
        } else {
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = fieldModifier,
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = slots.label(),
                placeholder = slots.placeholder(),
                leadingIcon = slots.leadingIcon(),
                trailingIcon = slots.trailingIcon(),
                supportingText = slots.supportingText(),
                isError = isError,
                visualTransformation = transformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                shape = skin.fieldShape,
                colors = fieldColors,
            )
        }

        if (hasFormattingBar && enabled && !readOnly) {
            MarkdownFormattingBar(
                value = value,
                onEdit = { action, edit ->
                    onValueChange(edit.toTextFieldValue())
                    onMarkdownFormat(action)
                },
                shape = skin.formattingBarShape,
                containerColor = skin.formattingBarColor,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** What a search field leads with when its caller names no icon of its own. */
private val SearchLeadingIcon: IconSource = IconSource.Vector(imageVector = Icons.Outlined.Search)
