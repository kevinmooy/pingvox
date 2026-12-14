package app.pingvox

import android.app.Activity
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

internal object ComposePanels {
    fun view(activity: Activity, root: android.view.View = activity.window.decorView): ComposeView {
        // Each window recomposer needs owners on its own decor view.
        if (root.findViewTreeLifecycleOwner() == null) {
            val owner = object : SavedStateRegistryOwner {
                override val lifecycle = LifecycleRegistry(this)
                val state = SavedStateRegistryController.create(this)
                override val savedStateRegistry get() = state.savedStateRegistry
            }
            owner.state.performRestore(null)
            owner.lifecycle.currentState = Lifecycle.State.STARTED
            root.setViewTreeLifecycleOwner(owner)
            root.setViewTreeSavedStateRegistryOwner(owner)
            root.addOnAttachStateChangeListener(object : android.view.View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(view: android.view.View) = Unit
                override fun onViewDetachedFromWindow(view: android.view.View) {
                    owner.lifecycle.currentState = Lifecycle.State.DESTROYED
                }
            })
        }
        return ComposeView(activity)
    }
}
