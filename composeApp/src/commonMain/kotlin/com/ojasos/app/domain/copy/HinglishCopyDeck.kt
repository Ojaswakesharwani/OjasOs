package com.ojasos.app.domain.copy

object HinglishCopyDeck {
    fun greetingNormal(userName: String, callerName: String, taskCount: Int): String =
        "Hey $userName, $callerName here—evening check-in time! Aaj ke $taskCount tasks ka quick update le lein?"

    fun greetingMissedLastNight(userName: String, missedTaskCount: Int): String =
        "Hey $userName! Kal raat 5 calls miss ho gaye the, toh pehle kal ke $missedTaskCount pending tasks lock kar lein, phir aaj ka dekhte hain?"

    fun retrySubtitle(attempt: Int, maxAttempts: Int, userName: String): String =
        "Attempt $attempt of $maxAttempts • Bas 2 minute lagenge, $userName"

    fun readingTask(taskTitle: String): String =
        "Next up—‘$taskTitle’. Yeh complete ho gaya, ya kal pe shift karein?"

    fun taskMarkedDone(index: Int): String =
        if (index % 2 == 0) "Sorted! Mark kar diya." else "Nice, yeh bhi done."

    fun taskShiftedToTomorrow(): String =
        "No stress, isko kal ki list mein move kar diya hai."

    fun taskDropped(): String =
        "Got it, isko drop kar diya hai."

    fun closingCall(userName: String, completedCount: Int, carriedCount: Int): String =
        "Bas itna hi tha! Saara status update ho gaya hai—$completedCount done, $carriedCount kal ke liye shift kar diya hai. Have a peaceful night, $userName."

    fun emptyState(userName: String): String =
        "Aaj ki list bilkul clean hai, $userName. Kuch add karna hai, ya aaj chill day hai?"

    fun missedBannerTitle(userName: String): String =
        "Kal raat 5 calls miss ho gaye the, $userName"

    fun missedBannerSubtitle(pendingCount: Int): String =
        "$pendingCount tasks from yesterday still need a status update."

    fun voicePreviewSample(userName: String, callerName: String): String =
        "Hey $userName, $callerName here! Aaj ka evening check-in ready hai—bas 2 minute lagenge."
}
