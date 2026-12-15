-keep public class com.google.android.gms.* { public *; }
-keepnames @com.google.android.gms.common.annotation.KeepName class *
-keepclassmembernames class * {
    @com.google.android.gms.common.annotation.KeepName *;
}

-keep @interface androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclasseswithmembers class * { @androidx.annotation.Keep *; }

-keep class org.webrtc.* { *; }
-keep class org.webrtc.audio.* { *; }
-keep class org.webrtc.voiceengine.* { *; }
-keep class org.telegram.messenger.* { *; }
-keep class org.telegram.messenger.camera.* { *; }
-keep class org.telegram.messenger.secretmedia.* { *; }
-keep class org.telegram.messenger.support.* { *; }
-keep class org.telegram.messenger.support.* { *; }
-keep class org.telegram.messenger.time.* { *; }
-keep class org.telegram.messenger.video.* { *; }
-keep class org.telegram.messenger.voip.* { *; }
-keep class org.telegram.SQLite.** { *; }
-keep class org.telegram.tgnet.ConnectionsManager { *; }
-keep class org.telegram.tgnet.NativeByteBuffer { *; }
-keep class org.telegram.tgnet.RequestTimeDelegate { *; }
-keep class org.telegram.tgnet.RequestDelegate { *; }
-keep class org.telegram.ui.Stories.recorder.FfmpegAudioWaveformLoader { *; }
-keep class androidx.mediarouter.app.MediaRouteButton { *; }
-keepclassmembers class ** {
    @android.webkit.JavascriptInterface <methods>;
}

-keep class org.telegram.utils.code.highlight.PrismaHighlighter {
    private static native <methods>;
}

# https://developers.google.com/ml-kit/known-issues#android_issues
-keep class com.google.mlkit.nl.languageid.internal.LanguageIdentificationJni { *; }

# Huawei Services
-keep class com.huawei.hianalytics.**{ *; }
-keep class com.huawei.updatesdk.**{ *; }
-keep class com.huawei.hms.**{ *; }

# Don't warn about checkerframework and Kotlin annotations
-dontwarn org.checkerframework.**
-dontwarn javax.annotation.**

-keep class io.nano.tex.** {*;}

-keep class org.telegram.tgnet.** { *; }

# JLatexMath: macro/atom classes are loaded reflectively by Class.forName
-keep class org.scilab.forge.jlatexmath.** { *; }
-keep class ru.noties.jlatexmath.** { *; }
-dontwarn org.scilab.forge.jlatexmath.**

-keep class org.telegram.margelet.** { *; }
-keep interface org.telegram.margelet.MargeletHooks$FetchCallback { *; }
-keep interface org.telegram.margelet.MargeletHookCall { *; }
-keep interface org.telegram.margelet.MargeletFiles$Picked { *; }
-keep class de.robv.android.xposed.** { *; }
-keep class top.canyie.pine.** { *; }
-dontwarn top.canyie.pine.**
-keep class com.chaquo.python.** { *; }
-dontwarn com.chaquo.python.**
-keep class kotlin.** { *; }
-keep class com.exteragram.** { *; }
-dontwarn kotlin.**
-keep class org.mvel2.** { *; }
-dontwarn org.mvel2.**
-keep class com.android.dx.** { *; }
-dontwarn com.android.dx.**
-dontwarn java.beans.**
-dontwarn javax.**
-keep class org.telegram.ui.Components.UItem { *; }
-keep class org.telegram.ui.Components.UItem$* { *; }
-keep class org.telegram.ui.Components.UniversalAdapter { *; }
-keep class org.telegram.ui.Components.UniversalRecyclerView { *; }
-keep class org.telegram.ui.Components.BulletinFactory { *; }
-keep class org.telegram.ui.Components.Bulletin { *; }
-keep class org.telegram.ui.Components.ItemOptions { *; }
-keep class org.telegram.ui.Components.LayoutHelper { *; }
-keep class org.telegram.ui.ActionBar.Theme { *; }
-keep class org.telegram.ui.ActionBar.AlertDialog { *; }
-keep class org.telegram.ui.ActionBar.AlertDialog$* { *; }
-keep class org.telegram.ui.ActionBar.BaseFragment { *; }
-keep class org.telegram.ui.ActionBar.ActionBar { *; }
-keep class org.telegram.ui.Cells.** { *; }
-keepclassmembers class org.telegram.ui.ChatActivity { *; }
-keepclassmembers class org.telegram.ui.ProfileActivity { *; }
-keepclassmembers class org.telegram.ui.LaunchActivity { *; }

# Use -keep to explicitly keep any other classes shrinking would remove
-dontoptimize
-dontobfuscate
-keep class org.telegram.margelet.MargyMusicPython { *; }