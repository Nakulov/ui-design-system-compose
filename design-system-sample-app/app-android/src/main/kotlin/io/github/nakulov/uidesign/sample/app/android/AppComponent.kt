package io.github.nakulov.uidesign.sample.app.android

import dagger.Component
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.app.StrataApp

@StrataApp
@Component(modules = [StrataAppModule::class])
internal interface AppComponent {

    fun getActivityFactories(): ActivityFactories
}
