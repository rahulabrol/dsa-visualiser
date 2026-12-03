package com.rahulabrol.dsa.visualiser

import com.rahulabrol.dsa.visualiser.data.BundledLessonContent
import com.rahulabrol.dsa.visualiser.data.LessonContent
import com.rahulabrol.dsa.visualiser.data.SettingsStudyStore
import com.rahulabrol.dsa.visualiser.data.StudyStore

/**
 * The app's dependencies, wired by hand: no DI framework, which keeps the APK small and the
 * wiring readable. ViewModels receive what they need from here through their constructors.
 */
class AppContainer(
    val studyStore: StudyStore = SettingsStudyStore(),
    val lessonContent: LessonContent = BundledLessonContent(),
)
