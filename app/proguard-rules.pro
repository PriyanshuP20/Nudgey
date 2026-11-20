# Project-specific R8 rules.

# Kotlin's multifile facade classes (StringsKt__*) are split into a superclass
# chain. AGP 9's R8 optimization can repackage them so the superclass becomes
# package-private while the subclass lands in another package, which throws at
# runtime when Firebase Sessions calls buildString():
#
#   IllegalAccessError: Class kotlin.text.n extended by class ee2 is inaccessible
#
# Keep the Kotlin text facades intact (names, access, members).
-keep class kotlin.text.** { *; }

# Room generates *Database_Impl classes that WorkManager instantiates through
# reflection (Class.getDeclaredConstructor). Room 2.6.1 only keeps the class,
# not the constructor, so R8 full mode strips it and startup fails with:
#
#   NoSuchMethodException: androidx.work.impl.WorkDatabase_Impl.<init> []
-keep class * extends androidx.room.RoomDatabase { <init>(); }
