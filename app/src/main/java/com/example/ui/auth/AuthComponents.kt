package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

enum class AuthDestination {
    WELCOME,
    LOGIN,
    REGISTER,
    GUEST
}

enum class AuthBlobPlacement {
    TOP_LEFT_CLOUD,
    LEFT_PEEK,
    BOTTOM_RIGHT_PEEK,
    TOP_ARC
}

data class AuthPalette(
    val isDark: Boolean,
    val background: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val fieldBg: Color,
    val fieldBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val cyanPrimary: Color,
    val cyanSoftBg: Color,
    val cyanBorder: Color,
    val topControlBg: Color,
    val googleButtonBg: Color,
    val googleButtonBorder: Color,
    val errorBg: Color,
    val errorText: Color,
    val successBg: Color,
    val successText: Color
)

fun authPaletteFor(isDark: Boolean): AuthPalette = if (isDark) {
    AuthPalette(
        isDark = true,
        background = Color(0xFF05070B),
        cardBg = Color(0xEE101218),
        cardBorder = Color(0x28FFFFFF),
        fieldBg = Color(0xFF171A22),
        fieldBorder = Color(0xFF2B303C),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFB5BDC9),
        textMuted = Color(0xFF7D8796),
        cyanPrimary = Color(0xFF33BFFF),
        cyanSoftBg = Color(0x1633BFFF),
        cyanBorder = Color(0x5533BFFF),
        topControlBg = Color(0xFF11151E),
        googleButtonBg = Color(0xFF151821),
        googleButtonBorder = Color(0xFF2D3340),
        errorBg = Color(0x24FF5252),
        errorText = Color(0xFFFF8A80),
        successBg = Color(0x2000E676),
        successText = Color(0xFF69F0AE)
    )
} else {
    AuthPalette(
        isDark = false,
        background = Color(0xFFEEF4FA),
        cardBg = Color(0xF5FFFFFF),
        cardBorder = Color(0x220F172A),
        fieldBg = Color(0xFFF3F6FA),
        fieldBorder = Color(0xFFD2DCE8),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        textMuted = Color(0xFF64748B),
        cyanPrimary = Color(0xFF0EA5E9),
        cyanSoftBg = Color(0x140EA5E9),
        cyanBorder = Color(0x550EA5E9),
        topControlBg = Color(0xEEFFFFFF),
        googleButtonBg = Color(0xFFFFFFFF),
        googleButtonBorder = Color(0xFFD2DCE8),
        errorBg = Color(0x16DC2626),
        errorText = Color(0xFFB91C1C),
        successBg = Color(0x16059669),
        successText = Color(0xFF047857)
    )
}

@Composable
fun AuthTopControlsBar(
    palette: AuthPalette,
    showBack: Boolean,
    isArabic: Boolean,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = palette.topControlBg,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("auth_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Surface(
                onClick = onToggleTheme,
                shape = CircleShape,
                color = palette.topControlBg,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("auth_theme_toggle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (palette.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (isArabic) "تبديل المظهر" else "Toggle theme",
                        tint = palette.cyanPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Surface(
            onClick = onToggleLanguage,
            shape = RoundedCornerShape(24.dp),
            color = palette.topControlBg,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("auth_language_toggle_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Language,
                    contentDescription = if (isArabic) "تبديل اللغة" else "Toggle language",
                    tint = palette.cyanPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isArabic) "AR" else "EN",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = palette.textPrimary
                )
            }
        }
    }
}

@Composable
fun AuthCardShell(
    palette: AuthPalette,
    blobPlacement: AuthBlobPlacement,
    modifier: Modifier = Modifier,
    clipCloudInside: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .padding(horizontal = 20.dp)
            .drawBehind {
                // Soft ambient cyan halo around card matching reference screenshots
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.cyanPrimary.copy(alpha = if (palette.isDark) 0.14f else 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.45f),
                        radius = size.maxDimension * 0.72f
                    )
                )

                // Peeking blue/indigo shapes behind the floating card
                when (blobPlacement) {
                    AuthBlobPlacement.LEFT_PEEK -> {
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF33A1FF), Color(0xFF5D6FE8)),
                                start = Offset(-size.width * 0.18f, size.height * 0.18f),
                                end = Offset(size.width * 0.10f, size.height * 0.58f)
                            ),
                            radius = size.width * 0.34f,
                            center = Offset(-size.width * 0.04f, size.height * 0.36f)
                        )
                    }
                    AuthBlobPlacement.BOTTOM_RIGHT_PEEK -> {
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF359BFF), Color(0xFF7063E8)),
                                start = Offset(size.width * 0.65f, size.height * 0.42f),
                                end = Offset(size.width * 1.1f, size.height * 1.05f)
                            ),
                            radius = size.width * 0.40f,
                            center = Offset(size.width * 0.88f, size.height * 0.76f)
                        )
                    }
                    AuthBlobPlacement.TOP_ARC -> {
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF34B3FF), Color(0xFF5579E6)),
                                start = Offset(size.width * 0.2f, -size.height * 0.08f),
                                end = Offset(size.width * 0.8f, size.height * 0.12f)
                            ),
                            radius = size.width * 0.28f,
                            center = Offset(size.width * 0.5f, size.height * 0.06f)
                        )
                    }
                    AuthBlobPlacement.TOP_LEFT_CLOUD -> Unit
                }
            }
    ) {
        val shape = RoundedCornerShape(30.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (palette.isDark) 24.dp else 14.dp,
                    shape = shape,
                    ambientColor = palette.cyanPrimary.copy(alpha = 0.22f),
                    spotColor = Color.Black.copy(alpha = if (palette.isDark) 0.55f else 0.18f)
                )
                .clip(shape)
                .background(palette.cardBg)
                .border(1.dp, palette.cardBorder, shape)
        ) {
            if (clipCloudInside && blobPlacement == AuthBlobPlacement.TOP_LEFT_CLOUD) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .align(Alignment.TopStart)
                ) {
                    val cloudBrush = Brush.linearGradient(
                        colors = listOf(Color(0xFF36C2FF), Color(0xFF28A9FA))
                    )
                    drawCircle(
                        brush = cloudBrush,
                        radius = size.height * 0.62f,
                        center = Offset(size.height * 0.34f, size.height * 0.24f)
                    )
                    drawCircle(
                        brush = cloudBrush,
                        radius = size.height * 0.44f,
                        center = Offset(size.height * 0.84f, size.height * 0.18f)
                    )
                    drawCircle(
                        brush = cloudBrush,
                        radius = size.height * 0.46f,
                        center = Offset(size.height * 0.14f, size.height * 0.56f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                content = content
            )
        }
    }
}

@Composable
fun VoltCoreScriptWordmark(
    palette: AuthPalette,
    fontSize: Int = 34,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Volt Core",
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontStyle = FontStyle.Italic,
        fontSize = fontSize.sp,
        letterSpacing = (-0.5).sp,
        color = palette.cyanPrimary,
        modifier = modifier
    )
}

@Composable
fun AuthPillTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    palette: AuthPalette,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    testTag: String = ""
) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(palette.fieldBg)
            .border(1.dp, palette.fieldBorder, shape)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 14.sp,
                    color = palette.textMuted
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 14.5.sp,
                    color = palette.textPrimary
                ),
                cursorBrush = SolidColor(palette.cyanPrimary),
                visualTransformation = if (isPassword && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp)
                    .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            )
        }

        if (isPassword && onTogglePasswordVisibility != null) {
            IconButton(
                onClick = onTogglePasswordVisibility,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    tint = palette.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AuthCyanButton(
    text: String,
    palette: AuthPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val shape = RoundedCornerShape(28.dp)
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.cyanPrimary,
            contentColor = Color.White,
            disabledContainerColor = palette.cyanPrimary.copy(alpha = 0.45f),
            disabledContentColor = Color.White.copy(alpha = 0.7f)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 52.dp)
            .shadow(
                elevation = if (enabled) 14.dp else 0.dp,
                shape = shape,
                ambientColor = palette.cyanPrimary.copy(alpha = 0.5f),
                spotColor = palette.cyanPrimary.copy(alpha = 0.55f)
            )
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White
            )
        }
    }
}

@Composable
fun AuthGoogleButton(
    text: String,
    palette: AuthPalette,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "auth_google_button"
) {
    Surface(
        onClick = { if (!isLoading) onClick() },
        shape = RoundedCornerShape(28.dp),
        color = palette.googleButtonBg,
        border = BorderStroke(1.dp, palette.googleButtonBorder),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = palette.cyanPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                GoogleGLogo(modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = text,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    color = palette.textPrimary
                )
            }
        }
    }
}

@Composable
fun AuthGuestButton(
    text: String,
    palette: AuthPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "auth_guest_button"
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = palette.cyanSoftBg,
        border = BorderStroke(1.dp, palette.cyanBorder),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.PersonOutline,
                contentDescription = null,
                tint = palette.cyanPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                color = palette.cyanPrimary
            )
        }
    }
}

@Composable
fun AuthStatusBanner(
    message: String,
    isError: Boolean,
    palette: AuthPalette,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isError) palette.errorBg else palette.successBg)
            .border(
                width = 1.dp,
                color = (if (isError) palette.errorText else palette.successText).copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = message,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = if (isError) palette.errorText else palette.successText
        )
    }
}

@Composable
fun AuthLinkText(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp,
            color = color
        )
    }
}

@Composable
private fun GoogleGLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.21f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -150f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.50f, size.height * 0.50f),
            end = Offset(size.width - inset * 0.6f, size.height * 0.50f),
            strokeWidth = stroke * 0.92f,
            cap = StrokeCap.Butt
        )
    }
}
