package com.thegeekeuhhhhhhhindustries.pokedle

import android.app.Activity
import android.content.pm.PackageManager
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [24, 36])
class ActivitiesTest {
    private fun launchAndRecreate(activity: Class<out Activity>) {
        ActivityScenario.launch(activity).use { it.recreate() }
    }

    @Test
    fun everyScreenSurvivesRecreation() {
        listOf(MainActivity::class.java, Game::class.java, Pokedex::class.java).forEach(::launchAndRecreate)
    }

    @Test
    fun appCannotReachTheInternet() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val requested = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions
        assertFalse(requested.orEmpty().contains("android.permission.INTERNET"))
    }
}
