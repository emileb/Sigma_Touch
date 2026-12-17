package com.opentouchgaming.sigmatouch

import android.app.Activity
import android.app.AlertDialog
import androidx.core.util.Pair
import com.opentouchgaming.androidcore.AppInfo
import com.opentouchgaming.androidcore.DebugLog
import com.opentouchgaming.androidcore.GameEngine
import com.opentouchgaming.androidcore.SubGame
import com.opentouchgaming.androidcore.Utils
import com.opentouchgaming.androidcore.common.GameLauncherInterface
import com.opentouchgaming.saffal.FileSAF
import com.opentouchgaming.sigmatouch.engineoptions.EngineOptionsUnrealGold
import java.util.ArrayList

// Unreal Gold 226 (Unreal + Return to Na Pali), run by the UT99 engine built with UNREAL_GOLD.
class UnrealGoldLauncher : GameLauncherInterface
{
    private val log = DebugLog(DebugLog.Module.CONTROLS, "UnrealGoldLauncher")

    val SUB_DIR = "UnrealGold"

    val WEAPON_WHEEL_NBR = 10

    override fun updateSubGames(engine: GameEngine, availableSubGames: ArrayList<SubGame>)
    {
        log.log(DebugLog.Level.D, "updateSubGames")

        availableSubGames.clear()

        FileSAF(runDirectory).mkdirs()

        // UPak.u (Return to Na Pali) is only in Unreal Gold.
        SubGame.addGame(availableSubGames, runDirectory, secondaryDirectory, SUB_DIR, "", 0, WEAPON_WHEEL_NBR,
                arrayOf("System/UPak.u", "System/Engine.u"), R.drawable.unrealgold_icon, "Unreal Gold",
                "Copy your Unreal Gold folders (System, Maps, Textures, Sounds, Music) to: ",
                "Put your Unreal Gold folders here.txt")

        for (game in availableSubGames)
        {
            if (game.getName() != null && game.getRootPath() != null)
            {
                game.load(AppInfo.getContext())
            }
        }
    }

    override fun getRunDirectory(): String
    {
        return AppInfo.getAppDirectory() + "/$SUB_DIR"
    }

    override fun getSecondaryDirectory(): String?
    {
        val secFolder = AppInfo.getAppSecDirectory()

        return if (secFolder != null) "$secFolder/$SUB_DIR" else null
    }

    override fun getQuickCommandsDirectory(subGame: SubGame): Pair<String, String>
    {
        val commonPath = AppInfo.getQuickCommandsPath() + "/" + SUB_DIR
        val modPath = commonPath + "/" + subGame.name
        return Pair(commonPath, modPath)
    }

    override fun getArgs(engine: GameEngine, subGame: SubGame): String
    {
        // SAF storage can't resolve the engine's CWD-relative lookups, so pass
        // -GamePath= for absolute rewrites (Core/Src/UnMisc.cpp).
        var args = ""
        if (secondaryDirectory != null && subGame.rootPath != null && subGame.rootPath.contentEquals(secondaryDirectory!!))
        {
            args += " -GamePath=" + Utils.quoteString(secondaryDirectory)
        }

        return args
    }

    override fun checkForDownloads(activity: Activity, engine: GameEngine, subGame: SubGame): Boolean
    {
        if (!isRetail226(subGame))
        {
            AlertDialog.Builder(activity)
                .setTitle("Unreal Gold 226 needed")
                .setMessage("These game files are not the original Unreal Gold version 226 (the OldUnreal 227 patch, for example, " +
                            "is a different engine). Use files from the Unreal Gold CD or the GOG/Steam release without the 227 patch.")
                .setPositiveButton(android.R.string.ok, null)
                .show()
            return true
        }

        EngineOptionsUnrealGold().seedIniFiles(activity)
        return false
    }

    // Retail 226 packages are file version 68, licensee 0; 227 packages differ.
    private fun isRetail226(subGame: SubGame): Boolean
    {
        for (pkg in arrayOf("Core.u", "Engine.u"))
        {
            val header = ByteArray(8)
            try
            {
                FileSAF(subGame.rootPath + "/System/" + pkg).inputStream.use { if (it.read(header) != 8) return false }
            }
            catch (e: Exception)
            {
                log.log(DebugLog.Level.E, "Can not read $pkg: ${e.message}")
                return false
            }
            val tag = byteArrayOf(0xC1.toByte(), 0x83.toByte(), 0x2A, 0x9E.toByte())
            if (!header.copyOfRange(0, 4).contentEquals(tag) || header[4].toInt() != 68 || header[5].toInt() != 0 ||
                header[6].toInt() != 0 || header[7].toInt() != 0)
                return false
        }
        return true
    }
}
