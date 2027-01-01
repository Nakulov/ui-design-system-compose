package io.github.nakulov.uidesign.compose.sample.app.desktop

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory

@StrataApp
@Component(modules = [StrataAppModule::class])
internal interface AppComponent {

    fun getMainStack(): StackFactory<MainStack>
}
