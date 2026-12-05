# Gson reads and writes every model by field name: the project has no @SerializedName anywhere,
# so renaming or removing a field silently breaks parsing. Keep the shapes it touches.
-keepattributes Signature, InnerClasses, EnclosingMethod
# Keeping only the fields is not enough: Retrofit resolves each service method's generic return type
# (ApiResponse<SomeDto>) by reflection, and R8 full mode keeps a generic signature only for types it
# also keeps. Lose it and Gson hands back a LinkedTreeMap, which blows up as a ClassCastException in
# the repository rather than at the parse site.
-keep class com.example.languagelearning.data.** { *; }
-keep class com.example.languagelearning.domain.** { *; }
-keep class com.example.languagelearning.core.network.** { *; }
-keep class com.example.languagelearning.core.security.StoredToken { *; }
-keep class com.example.languagelearning.core.notification.** { *; }

# WorkManager instantiates workers reflectively by class name (manifest classes are kept by AGP).
-keep class * extends androidx.work.ListenableWorker { <init>(...); }

# Room (pulled in by WorkManager) builds its generated *_Impl database with a reflective call to the
# no-arg constructor, which nothing in the code references, so R8 full mode drops it.
-keep class * extends androidx.room.RoomDatabase { <init>(); }

# FileAssessmentAttemptStore resolves an anonymous TypeToken's type argument at runtime. R8 full mode
# merges such classes away and the generic supertype goes with them, despite -keepattributes Signature.
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken

# SnapshotCache hands Gson these holders as a plain Class, so Gson resolves their List<Course>,
# List<CourseUnit>, ... field types by reflection. R8 full mode keeps a generic signature only for a
# type it also keeps, so unkept they parse back as List<LinkedTreeMap> and the first read crashes
# (ClassCastException in CourseUiState.homeCourse). Old snapshot files are dropped on update anyway,
# so the field names changing on disk costs nothing.
-keep class com.example.languagelearning.feature.**Snapshot { *; }
# The dashboard snapshot nests these, and DashboardSection<T>/TodaysTasks carry the generics, so they
# need the same treatment.
-keep class com.example.languagelearning.feature.home.HomeDashboard { *; }
-keep class com.example.languagelearning.feature.home.DashboardSection { *; }
-keep class com.example.languagelearning.feature.home.TodaysTasks { *; }
-keep class com.example.languagelearning.feature.home.HomeDashboardKey { *; }
