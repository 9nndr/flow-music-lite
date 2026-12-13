package io.github.aedev.flow.data.profile

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Finishes the bookkeeping the first process after a profile switch owes the profile registry. */
@Singleton
class PostSwitchWork
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        suspend fun runIfSwitched() {
            ActiveProfile.registry(context).finishPostSwitch()
        }
    }
