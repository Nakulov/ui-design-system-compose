package io.github.nakulov.uidesign.compose.sample.app.android

import android.app.Application
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.activity.InjectedApplication

// Граф — один на приложение, поэтому живёт здесь, а не в Activity: её пересоздаёт поворот.
internal class SampleApplication :
    Application(),
    InjectedApplication {

    override val activityFactories: ActivityFactories by lazy {
        DaggerAppComponent.create()
            .getActivityFactories()
    }
}
