package com.example.languagelearning.app.navigation

import com.example.languagelearning.feature.auth.navigation.authScreens
import com.example.languagelearning.feature.course.navigation.courseScreens
import com.example.languagelearning.feature.home.navigation.homeScreens
import com.example.languagelearning.feature.lesson.navigation.lessonScreens
import com.example.languagelearning.feature.review.navigation.reviewScreens
import com.example.languagelearning.feature.lookup.navigation.lookupScreens
import com.example.languagelearning.feature.practice.navigation.practiceScreens
import com.example.languagelearning.feature.assessment.navigation.assessmentScreens
import com.example.languagelearning.feature.planner.navigation.plannerScreens
import com.example.languagelearning.feature.progress.navigation.progressScreens
import com.example.languagelearning.feature.community.navigation.communityScreens
import com.example.languagelearning.feature.profile.navigation.profileScreens
import com.example.languagelearning.feature.state.navigation.stateScreens
import com.example.languagelearning.feature.chat.navigation.chatScreens

/** Stable route IDs match the Figma handoff; individual screens remain owned by their feature. */
val studyScreens = authScreens + courseScreens + homeScreens + lessonScreens + reviewScreens + lookupScreens + practiceScreens + assessmentScreens + plannerScreens + progressScreens + communityScreens + profileScreens + stateScreens + chatScreens
