package com.opentouchgaming.sigmatouch.engineoptions

// Unreal Gold runs on the UT99 engine source: same options, own settings and ini files.
class EngineOptionsUnrealGold : EngineOptionsUT99()
{
    override val PREFIX: String get() = "unrealgold"
    override val title: String get() = "Unreal Gold"
    override val iniFilename: String get() = "UnrealGold.ini"
    override val userIniFilename: String get() = "UnrealGoldUser.ini"
}
