# R8 rules for release builds (R8 full mode, code + resource shrinking).
# AndroidX, Navigation, Gson 2.11+, Google Mobile Ads and Play Billing ship their
# own consumer rules; only the app's own reflection-based code needs rules here.

# Keep line numbers so Play Console crash reports can be de-obfuscated with the
# uploaded mapping.txt.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# questions.json is parsed by Gson through reflection. Keep the models (and the
# private QuestionData wrapper) with their field names and generic signatures.
# This rule used to name the old com.ipf package, so it matched nothing after
# the rename.
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.gooseco.technicalrulesquiz.data.model.** { *; }
-keep class com.gooseco.technicalrulesquiz.data.repository.QuizRepository$QuestionData { *; }
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}
