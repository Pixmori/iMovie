package com.github.imovie.ui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.imovie.ui.DigitVisualTransformation
import com.google.accompanist.insets.statusBarsPadding

/**
 * @PackageName : com.github.imovie.ui.widget
 * @Author : Waiting
 * @Date :   2022/2/8 19:24
 */
@Composable
fun SearchTopBar(
    textFieldValue: MutableState<TextFieldValue>,
    hintText: String = "请输搜索内容",
    focusRequester: FocusRequester,
    navigationBlock: () -> Unit,
    valueChangeBlock: (String) -> Unit,
) {
    Row(modifier = Modifier.statusBarsPadding(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { navigationBlock() }, modifier = Modifier.size(30.dp)) {
            Icon(
                Icons.Filled.ArrowBack,
                contentDescription = null,
                tint = MaterialTheme.colors.onPrimary
            )
        }

        Row(
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .background(MaterialTheme.colors.onBackground, shape = RoundedCornerShape(50.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = textFieldValue.value, onValueChange = {
                    if (it.text.length <= 16) {
                        textFieldValue.value=it
                        valueChangeBlock(it.text)
                    }

                },
                textStyle = LocalTextStyle.current.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colors.secondary,
                    fontSize = 14.sp,
                ),
                visualTransformation = DigitVisualTransformation(16),
                maxLines = 1,
                singleLine = true,
                cursorBrush = SolidColor(MaterialTheme.colors.onPrimary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(onSearch = {}),
                decorationBox = {
                    if (textFieldValue.value.text.isEmpty()) {
                        Text(
                            modifier = Modifier
                                .padding(horizontal = 38.dp)
                                .wrapContentHeight()
                                .align(Alignment.CenterVertically),
                            text = hintText,
                            fontSize = 14.sp,
                            color = MaterialTheme.colors.onPrimary.copy(0.5F)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colors.onPrimary.copy(0.5F)
                        )
                        it.invoke()

                        if (textFieldValue.value.text.isNotEmpty()) {
                            Spacer(modifier = Modifier.weight(1F))
                            Icon(
                                Icons.Filled.Clear,
                                tint = MaterialTheme.colors.onPrimary,
                                contentDescription = null,
                                modifier = Modifier.clickable {
                                    textFieldValue.value=textFieldValue.value.copy("")
                                    valueChangeBlock("")
                                })
                        }
                    }
                }, modifier = Modifier
                    .weight(1F)
                    .height(40.dp)
                    .background(MaterialTheme.colors.onBackground, shape = RoundedCornerShape(50))
                    .focusRequester(focusRequester)
            )
        }
    }
}