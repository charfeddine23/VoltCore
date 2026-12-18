package com.example.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.firebase.VoltCoreAuthManager
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthFlowScreen(
    isDarkMode: Boolean,
    isArabic: Boolean,
    initialDestination: AuthDestination = AuthDestination.WELCOME,
    onToggleDarkMode: () -> Unit,
    onToggleLanguage: () -> Unit,
    onGoogleAuthSuccess: (FirebaseUser) -> Unit,
    onEnterGuestMode: (String) -> Unit
) {
    val palette = remember(isDarkMode) { authPaletteFor(isDarkMode) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var destination by rememberSaveable { mutableStateOf(initialDestination) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var showResetSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = destination != AuthDestination.WELCOME) {
        statusMessage = null
        destination = AuthDestination.WELCOME
    }

    fun launchGoogleSignIn() {
        statusMessage = null
        isGoogleLoading = true
        VoltCoreAuthManager.onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = { user ->
                isGoogleLoading = false
                onGoogleAuthSuccess(user)
            },
            onAuthError = { msg ->
                isGoogleLoading = false
                statusIsError = true
                statusMessage = msg
            },
            onAuthCancelled = {
                isGoogleLoading = false
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .imePadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AuthTopControlsBar(
                palette = palette,
                showBack = destination != AuthDestination.WELCOME,
                isArabic = isArabic,
                onBack = {
                    statusMessage = null
                    destination = AuthDestination.WELCOME
                },
                onToggleTheme = onToggleDarkMode,
                onToggleLanguage = onToggleLanguage
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = destination,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 8 })
                            .togetherWith(fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 10 })
                    },
                    label = "authScreenTransition"
                ) { screen ->
                    when (screen) {
                        AuthDestination.WELCOME -> WelcomeAuthCard(
                            palette = palette,
                            isArabic = isArabic,
                            isGoogleLoading = isGoogleLoading,
                            statusMessage = statusMessage,
                            statusIsError = statusIsError,
                            onRegisterClick = {
                                statusMessage = null
                                destination = AuthDestination.REGISTER
                            },
                            onHaveAccountClick = {
                                statusMessage = null
                                destination = AuthDestination.LOGIN
                            },
                            onGoogleClick = ::launchGoogleSignIn,
                            onGuestClick = {
                                statusMessage = null
                                destination = AuthDestination.GUEST
                            }
                        )

                        AuthDestination.LOGIN -> LoginAuthCard(
                            palette = palette,
                            isArabic = isArabic,
                            isGoogleLoading = isGoogleLoading,
                            externalStatus = statusMessage,
                            externalStatusIsError = statusIsError,
                            onRegisterClick = {
                                statusMessage = null
                                destination = AuthDestination.REGISTER
                            },
                            onForgotPasswordClick = { showResetSheet = true },
                            onGoogleClick = ::launchGoogleSignIn,
                            onGuestClick = {
                                statusMessage = null
                                destination = AuthDestination.GUEST
                            },
                            onEmailSignInAttempt = { email, password ->
                                when {
                                    !email.contains("@") -> {
                                        statusIsError = true
                                        statusMessage = if (isArabic) {
                                            "يرجى إدخال بريد إلكتروني صحيح."
                                        } else {
                                            "Please enter a valid email address."
                                        }
                                    }
                                    password.length < 6 -> {
                                        statusIsError = true
                                        statusMessage = if (isArabic) {
                                            "يجب أن تكون كلمة المرور 6 أحرف على الأقل."
                                        } else {
                                            "Password must be at least 6 characters."
                                        }
                                    }
                                    else -> {
                                        statusIsError = true
                                        statusMessage = if (isArabic) {
                                            "تسجيل الدخول بالبريد يحتاج تفعيل مزوّد Email/Password في Firebase Console (volte-fef12). استخدم «المتابعة باستخدام Google» للدخول الفوري أو وضع الضيف."
                                        } else {
                                            "Email/Password sign-in requires enabling the provider in Firebase Console (volte-fef12). Use Continue with Google for instant cloud sign-in, or Guest Mode."
                                        }
                                    }
                                }
                            }
                        )

                        AuthDestination.REGISTER -> RegisterAuthCard(
                            palette = palette,
                            isArabic = isArabic,
                            externalStatus = statusMessage,
                            externalStatusIsError = statusIsError,
                            onLoginClick = {
                                statusMessage = null
                                destination = AuthDestination.LOGIN
                            },
                            onRegisterAttempt = { first, last, email, pass, confirm ->
                                when {
                                    first.isBlank() || last.isBlank() -> {
                                        statusIsError = true
                                        statusMessage = if (isArabic) {
                                            "يرجى إدخال الاسم الأول واسم العائلة."
                                        } else {
                                            "Please enter both first and last name."
                                        }
                                    }
                                    !email.contains("@") || !email.contains(".") -> {
                                        statusIsError = true
                                        statusMessage = if (isArabic) {
                                            "يرجى إدخال بريد إلكتروني صحيح."
                                        } else {
                                            "Please enter a valid email address."
                                        }
                                    }
                                    pass.length < 6 -> {
                                        statusIsError = true
                                        statusMessage = if (isArabic) {
                                            "كلمة المرور يجب ألا تقل عن 6 أحرف."
                                        } else {
                                            "Password must be at least 6 characters."
                                        }
                                    }
                                    pass != confirm -> {
                                        statusIsError = true
                                        statusMessage = if (isArabic) {
                                            "كلمتا المرور غير متطابقتين."
                                        } else {
                                            "Passwords do not match."
                                        }
                                    }
                                    else -> {
                                        statusIsError = false
                                        statusMessage = if (isArabic) {
                                            "تم التحقق من بياناتك بنجاح. لإنشاء حساب بريد فعلي، فعّل مزوّد Email/Password في Firebase Console (volte-fef12)، أو ادخل الآن فوراً عبر Google من صفحة الدخول."
                                        } else {
                                            "Your details look great. To create an email account, enable Email/Password in Firebase Console (volte-fef12), or continue right now with Google from Login."
                                        }
                                    }
                                }
                            }
                        )

                        AuthDestination.GUEST -> GuestAuthCard(
                            palette = palette,
                            isArabic = isArabic,
                            onBackClick = {
                                statusMessage = null
                                destination = AuthDestination.WELCOME
                            },
                            onConfirmGuest = { username ->
                                onEnterGuestMode(username)
                            }
                        )
                    }
                }
            }
        }

        if (showResetSheet) {
            ResetPasswordSheet(
                palette = palette,
                isArabic = isArabic,
                onDismiss = { showResetSheet = false }
            )
        }
    }
}

@Composable
private fun WelcomeAuthCard(
    palette: AuthPalette,
    isArabic: Boolean,
    isGoogleLoading: Boolean,
    statusMessage: String?,
    statusIsError: Boolean,
    onRegisterClick: () -> Unit,
    onHaveAccountClick: () -> Unit,
    onGoogleClick: () -> Unit,
    onGuestClick: () -> Unit
) {
    AuthCardShell(
        palette = palette,
        blobPlacement = AuthBlobPlacement.TOP_LEFT_CLOUD,
        clipCloudInside = true
    ) {
        Spacer(modifier = Modifier.height(62.dp))

        Text(
            text = if (isArabic) "مرحباً بك" else "Welcome",
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 28.sp,
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isArabic) "في " else "To ",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 28.sp,
                color = palette.textPrimary
            )
            VoltCoreScriptWordmark(palette = palette, fontSize = 31)
            Text(
                text = " !",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = palette.cyanPrimary
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            FeatureMiniChip(
                icon = Icons.Outlined.Bolt,
                label = if (isArabic) "طاقة حية" else "Live Power",
                palette = palette
            )
            FeatureMiniChip(
                icon = Icons.Outlined.Cable,
                label = if (isArabic) "فحص الكابل" else "Cable DNA",
                palette = palette
            )
            FeatureMiniChip(
                icon = Icons.Outlined.CloudSync,
                label = if (isArabic) "سحابة آمنة" else "Cloud Sync",
                palette = palette
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        if (statusMessage != null) {
            AuthStatusBanner(
                message = statusMessage,
                isError = statusIsError,
                palette = palette
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        AuthCyanButton(
            text = if (isArabic) "سجّل الآن !" else "Register now !",
            palette = palette,
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            testTag = "welcome_register_button"
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthCyanButton(
            text = if (isArabic) "لدي حساب بالفعل" else "Have an account",
            palette = palette,
            onClick = onHaveAccountClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            testTag = "welcome_login_button"
        )

        Spacer(modifier = Modifier.height(22.dp))

        AuthGoogleButton(
            text = if (isArabic) "المتابعة باستخدام Google" else "Continue with Google",
            palette = palette,
            isLoading = isGoogleLoading,
            onClick = onGoogleClick,
            testTag = "welcome_google_button"
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthGuestButton(
            text = if (isArabic) "وضع الضيف" else "Guest Mode",
            palette = palette,
            onClick = onGuestClick,
            testTag = "welcome_guest_button"
        )
    }
}

@Composable
private fun FeatureMiniChip(
    icon: ImageVector,
    label: String,
    palette: AuthPalette
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.cyanSoftBg,
        border = BorderStroke(1.dp, palette.cyanBorder.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.cyanPrimary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp,
                color = palette.cyanPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LoginAuthCard(
    palette: AuthPalette,
    isArabic: Boolean,
    isGoogleLoading: Boolean,
    externalStatus: String?,
    externalStatusIsError: Boolean,
    onRegisterClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onGoogleClick: () -> Unit,
    onGuestClick: () -> Unit,
    onEmailSignInAttempt: (String, String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    AuthCardShell(
        palette = palette,
        blobPlacement = AuthBlobPlacement.LEFT_PEEK
    ) {
        VoltCoreScriptWordmark(
            palette = palette,
            fontSize = 30,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = if (isArabic) "تسجيل الدخول" else "Login",
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isArabic) "سجّل دخولك للمتابعة إلى Volt Core" else "Sign in to continue",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 13.5.sp,
            color = palette.textSecondary
        )

        Spacer(modifier = Modifier.height(22.dp))

        AuthPillTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = if (isArabic) "بريدك الإلكتروني" else "Your Email Address",
            palette = palette,
            leadingIcon = Icons.Outlined.Email,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            testTag = "login_email_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthPillTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = if (isArabic) "كلمة المرور" else "Password",
            palette = palette,
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            testTag = "login_password_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            AuthLinkText(
                text = if (isArabic) "نسيت كلمة المرور؟" else "Forgot password?",
                color = palette.textSecondary,
                onClick = onForgotPasswordClick,
                testTag = "login_forgot_password_button"
            )
        }

        if (externalStatus != null) {
            AuthStatusBanner(
                message = externalStatus,
                isError = externalStatusIsError,
                palette = palette
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AuthLinkText(
                text = if (isArabic) "إنشاء حساب" else "Register",
                color = palette.cyanPrimary,
                onClick = onRegisterClick,
                testTag = "login_register_link"
            )
            AuthCyanButton(
                text = if (isArabic) "دخول" else "Sign in",
                palette = palette,
                onClick = { onEmailSignInAttempt(email.trim(), password) },
                modifier = Modifier.width(142.dp),
                testTag = "login_submit_button"
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        AuthGoogleButton(
            text = if (isArabic) "المتابعة باستخدام Google" else "Continue with Google",
            palette = palette,
            isLoading = isGoogleLoading,
            onClick = onGoogleClick,
            testTag = "login_google_button"
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthGuestButton(
            text = if (isArabic) "وضع الضيف" else "Guest Mode",
            palette = palette,
            onClick = onGuestClick,
            testTag = "login_guest_button"
        )
    }
}

@Composable
private fun RegisterAuthCard(
    palette: AuthPalette,
    isArabic: Boolean,
    externalStatus: String?,
    externalStatusIsError: Boolean,
    onLoginClick: () -> Unit,
    onRegisterAttempt: (String, String, String, String, String) -> Unit
) {
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    AuthCardShell(
        palette = palette,
        blobPlacement = AuthBlobPlacement.BOTTOM_RIGHT_PEEK
    ) {
        Text(
            text = if (isArabic) "إنشاء حساب" else "Register",
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = palette.textPrimary
        )

        Spacer(modifier = Modifier.height(20.dp))

        AuthPillTextField(
            value = firstName,
            onValueChange = { firstName = it },
            placeholder = if (isArabic) "الاسم الأول" else "First name",
            palette = palette,
            testTag = "register_first_name_input"
        )
        Spacer(modifier = Modifier.height(12.dp))

        AuthPillTextField(
            value = lastName,
            onValueChange = { lastName = it },
            placeholder = if (isArabic) "اسم العائلة" else "Last name",
            palette = palette,
            testTag = "register_last_name_input"
        )
        Spacer(modifier = Modifier.height(12.dp))

        AuthPillTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = if (isArabic) "البريد الإلكتروني" else "Email address",
            palette = palette,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            testTag = "register_email_input"
        )
        Spacer(modifier = Modifier.height(12.dp))

        AuthPillTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = if (isArabic) "كلمة المرور" else "Password",
            palette = palette,
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            testTag = "register_password_input"
        )
        Spacer(modifier = Modifier.height(12.dp))

        AuthPillTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = if (isArabic) "تأكيد كلمة المرور" else "Confirm password",
            palette = palette,
            isPassword = true,
            passwordVisible = confirmVisible,
            onTogglePasswordVisibility = { confirmVisible = !confirmVisible },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            testTag = "register_confirm_password_input"
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (externalStatus != null) {
            AuthStatusBanner(
                message = externalStatus,
                isError = externalStatusIsError,
                palette = palette
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AuthLinkText(
                text = if (isArabic) "تسجيل الدخول" else "Login",
                color = palette.cyanPrimary,
                onClick = onLoginClick,
                testTag = "register_login_link"
            )
            AuthCyanButton(
                text = if (isArabic) "تسجيل" else "Register",
                palette = palette,
                onClick = { onRegisterAttempt(firstName, lastName, email.trim(), password, confirmPassword) },
                modifier = Modifier.width(146.dp),
                testTag = "register_submit_button"
            )
        }
    }
}

@Composable
private fun GuestAuthCard(
    palette: AuthPalette,
    isArabic: Boolean,
    onBackClick: () -> Unit,
    onConfirmGuest: (String) -> Unit
) {
    var username by rememberSaveable { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AuthCardShell(
        palette = palette,
        blobPlacement = AuthBlobPlacement.TOP_ARC
    ) {
        VoltCoreScriptWordmark(
            palette = palette,
            fontSize = 30,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(palette.cyanSoftBg)
                .border(1.5.dp, palette.cyanBorder, CircleShape)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.PersonOutline,
                contentDescription = null,
                tint = palette.cyanPrimary,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isArabic) "وضع الضيف" else "Guest Mode",
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 25.sp,
            color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isArabic) {
                "أدخل اسم المستخدم للمتابعة إلى التطبيق"
            } else {
                "Enter your username to continue to the app"
            },
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 13.5.sp,
            color = palette.textSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        AuthPillTextField(
            value = username,
            onValueChange = {
                username = it
                errorMsg = null
            },
            placeholder = if (isArabic) "اسم المستخدم" else "Username",
            palette = palette,
            leadingIcon = Icons.Outlined.PersonOutline,
            testTag = "guest_username_input"
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.cyanSoftBg.copy(alpha = 0.65f))
                .border(1.dp, palette.cyanBorder.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = if (isArabic) {
                    "تُحفظ قياسات البطارية وسجلاتك محلياً على هذا الجهاز، ويمكنك ربط حساب Google في أي وقت لمزامنة السحابة."
                } else {
                    "Your battery logs and preferences are saved locally on this device, and you can link a Google account anytime."
                },
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = palette.textSecondary
            )
        }

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(10.dp))
            AuthStatusBanner(message = errorMsg!!, isError = true, palette = palette)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AuthLinkText(
                text = if (isArabic) "رجوع" else "Back",
                color = palette.cyanPrimary,
                onClick = onBackClick,
                testTag = "guest_back_link"
            )
            AuthCyanButton(
                text = if (isArabic) "تأكيد والدخول" else "Confirm & Enter",
                palette = palette,
                onClick = {
                    val trimmed = username.trim()
                    if (trimmed.length < 2) {
                        errorMsg = if (isArabic) {
                            "يرجى إدخال اسم من حرفين على الأقل."
                        } else {
                            "Please enter at least 2 characters."
                        }
                    } else {
                        onConfirmGuest(trimmed)
                    }
                },
                testTag = "guest_confirm_button"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResetPasswordSheet(
    palette: AuthPalette,
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var email by rememberSaveable { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (palette.isDark) Color(0xFF0E1117) else Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = palette.cyanPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (isArabic) "استعادة كلمة المرور" else "Reset Password",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = palette.textPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isArabic) {
                    "أدخل بريدك الإلكتروني وسنرسل لك رابط إعادة تعيين كلمة المرور."
                } else {
                    "Enter your email address and we will send you a password reset link."
                },
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = palette.textSecondary
            )

            Spacer(modifier = Modifier.height(18.dp))

            AuthPillTextField(
                value = email,
                onValueChange = { email = it; feedback = null },
                placeholder = if (isArabic) "البريد الإلكتروني" else "Email Address",
                palette = palette,
                leadingIcon = Icons.Outlined.Email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                testTag = "reset_email_input"
            )

            if (feedback != null) {
                Spacer(modifier = Modifier.height(12.dp))
                AuthStatusBanner(
                    message = feedback!!,
                    isError = feedbackIsError,
                    palette = palette
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuthLinkText(
                    text = if (isArabic) "إلغاء" else "Cancel",
                    color = palette.textSecondary,
                    onClick = onDismiss,
                    testTag = "reset_cancel_button"
                )
                Spacer(modifier = Modifier.width(12.dp))
                AuthCyanButton(
                    text = if (isArabic) "إرسال الرابط" else "Send Link",
                    palette = palette,
                    isLoading = isSending,
                    onClick = {
                        isSending = true
                        feedback = null
                        scope.launch {
                            val result = VoltCoreAuthManager.sendPasswordResetLink(email)
                            isSending = false
                            result.onSuccess {
                                feedbackIsError = false
                                feedback = if (isArabic) {
                                    "تم إرسال رابط إعادة التعيين إلى بريدك الإلكتروني."
                                } else {
                                    "A password reset link has been sent to your email."
                                }
                            }.onFailure { err ->
                                feedbackIsError = true
                                feedback = err.localizedMessage ?: if (isArabic) {
                                    "تعذّر إرسال الرابط. تأكد من تفعيل Email/Password في Firebase Console."
                                } else {
                                    "Unable to send reset link. Verify Email/Password is enabled in Firebase Console."
                                }
                            }
                        }
                    },
                    testTag = "reset_send_link_button"
                )
            }
        }
    }
}
