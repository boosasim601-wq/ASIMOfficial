package com.asimofficial.gameutility.util

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.asimofficial.gameutility.model.GameApp

object GameDetector {

    fun getInstalledGames(
        context: Context
    ): List<GameApp> {

        val packageManager =
            context.packageManager

        return packageManager
            .getInstalledApplications(
                PackageManager.GET_META_DATA
            )
            .asSequence()
            .filter { applicationInfo ->

                val launchIntent =
                    packageManager
                        .getLaunchIntentForPackage(
                            applicationInfo.packageName
                        )

                launchIntent != null
            }
            .filter { applicationInfo ->

                val isGameCategory =
                    applicationInfo.category ==
                        ApplicationInfo.CATEGORY_GAME

                val packageName =
                    applicationInfo.packageName
                        .lowercase()

                val knownGame =
                    KNOWN_GAME_KEYWORDS.any {
                        packageName.contains(it)
                    }

                isGameCategory || knownGame
            }
            .map { applicationInfo ->

                GameApp(
                    packageName =
                        applicationInfo.packageName,

                    appName =
                        packageManager
                            .getApplicationLabel(
                                applicationInfo
                            )
                            .toString(),

                    icon =
                        packageManager
                            .getApplicationIcon(
                                applicationInfo
                            )
                )
            }
            .distinctBy {
                it.packageName
            }
            .sortedBy {
                it.appName.lowercase()
            }
            .toList()
    }

    private val KNOWN_GAME_KEYWORDS =
        setOf(
            "freefire",
            "freefiremax",
            "pubg",
            "bgmi",
            "callofduty",
            "codmobile",
            "mobilelegends",
            "clashofclans",
            "clashroyale",
            "minecraft",
            "roblox",
            "fortnite",
            "asphalt",
            "efootball",
            "football",
            "gameloft",
            "garena",
            "supercell",
            "netease",
            "krafton",
            "activision"
        )
}