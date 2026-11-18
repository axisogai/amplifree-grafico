package io.github.zz9pa.amplifree.ui.graphic

/**
 * The real equipment each Amplifi model is based on, as listed on Line 6's public page
 * "Amplifi full list of amps and effects". Shown as a caption ("Based on ...") in the graphic editor.
 * Brand names belong to their owners and are used only to identify the modelled equipment.
 * Note: the upstream project's NOTICE.md covers display names only; this file is an addition of this fork.
 */
object Equivalences {
    private val AMPS = mapOf(
        "AngelPBall" to "2002 ENGL Powerball, channel 2 (Soft Lead)",
        "BlackfaceLux" to "Blackface Fender Deluxe Reverb",
        "BlackfaceVibro" to "Fender Vibroverb 6G16 2x10",
        "BomberUber" to "2002 Bogner Uberschall",
        "BomberXTC" to "2002 Bogner Ecstasy",
        "BritGain18" to "Marshall 1974X",
        "BritGainJ2000" to "OD2 channel of 2003 Marshall JCM 2000",
        "BritGainJ2000_2" to "2003 Marshall JCM2000 with front end driven by Prescription Electronics Germ pedal",
        "BritGainJ800" to "1990 Marshall JCM-800",
        "BritGainJ900Clean" to "Clean channel of 1992 Marshall JCM-900",
        "BritGainJ900Dist" to "Lead channel of 1992 Marshall JCM-900",
        "BritGainSilverJ" to "Marshall Silver Jubilee",
        "BritJMPre" to "Marshall JMP-1",
        "BritPlexi45" to "Marshall JTM-45 'block logo' head",
        "BritPlexiBass100" to "Input I of 1968 Marshall Super Bass Plexi head",
        "BritPlexiJumpLead" to "Marshall 'Plexi' Super Lead (Channel I and II jumpered)",
        "BritPlexiLead100" to "Marshall 'Plexi' Super Lead",
        "BritPlexiLead200" to "Input I of 1969 Marshall Major",
        "BritPlexiVariac" to "Marshall 100 watt Super Lead",
        "CaliCrunch" to "Drive channel of Mesa/Boogie Mark II-C+",
        "CaliDiamondPlate" to "Channel 3 of 2001 Mesa/Boogie Triple Rectifier Solo Head",
        "CitrusD30" to "2005 Orange AD30TC",
        "ClassA15" to "Channel 1 of Vox AC-15",
        "ClassA30Fawn" to "Normal channel of Non Top Boost Vox AC-30",
        "ClassA30TopBoost" to "Vox AC-30 Top Boost",
        "Connor50" to "2003 Cornford mk50h",
        "DeityCrunch" to "Channel 3 of 2003 Diezel VH4",
        "DeityLead" to "Channel 4 of 2003 Diezel VH4",
        "DeitySon" to "2003 Diezel Herbert",
        "DoubleShow" to "Fender Dual Showman",
        "DoubleVerb" to "Blackface Fender Twin Reverb",
        "GibtoneExpo" to "Gibson Model GA-18T Explorer",
        "Hiway100" to "Hiwatt DR-103",
        "JazzClean" to "Roland JC-120",
        "Line6BigBottom" to "Mesa/Boogie Triple Rectifier crossed with Rivera Los Lobottom sub rig",
        "Line6Boutique1" to "Clean channel of Dumble Overdrive Special",
        "Line6Fuzz" to "Arbiter Fuzz Face",
        "Line6JTS_45" to "JTM 45 preamp and tone stack; '58 Tweed Bassman power amp and transformer",
        "Line6ModernHiGain" to "Soldano X88R",
        "Line6Purge" to "Marshall JMP-1 preamp",
        "Line6Sparkle" to "'58 Tweed Bassman preamp and tone stack; Bandmaster power amp and transformer",
        "Line6Twang" to "'65 Blackface Deluxe Reverb preamp and tone stack; '58 Bassman power amp and transformer",
        "MatchChief" to "Matchless Chieftain",
        "MatchD30" to "Matchless DC-30",
        "MiniDouble" to "Fender Mini-Twin",
        "MississippiCriminal" to "Lead channel of 2002 Peavey 5150 MkII",
        "SilverfaceBass" to "Fender Bassman Head with 2x15 closed back cab (JBL speakers)",
        "SmallTweed" to "\"Wide Panel\" Fender Deluxe Reverb",
        "Solo100Head" to "Soldano SLO-100",
        "SuperO" to "Supro S6616",
        "SuperOThunder" to "Supro Thunderbolt",
        "TinyTweed" to "Fender Tweed Champ",
        "TreadplateDual" to "Channel 3 of Mesa/Boogie Dual Rectifier Solo head",
        "TweedBMan" to "Fender Bassman 4x10 Combo",
        "TwoTone" to "Gretsch 6156",
        "WishbookSilver12" to "Silvertone Twin Twelve head and cabinet combination",
        "ZenMaster" to "Budda Twinmaster 2x12 combo",
    )

    private val EFFECTS = mapOf(
        "AnalogChorus" to "Boss CE-1 Chorus Ensemble",
        "AnalogDelay" to "Boss DM2",
        "AnalogDelay_Mod" to "Electro-Harmonix Deluxe Memory Man",
        "AnalogSquareChorus" to "Boss CE-1 Chorus Ensemble",
        "AutoWah" to "Mu-Tron III envelope follower",
        "BassOverdrive" to "Tech 21 Bass Sans Amp",
        "BiasTremolo" to "1960 Vox AC-15 Tremolo",
        "BlueComp" to "Boss CS-1 Compression Sustainer, treble switch off",
        "BlueCompTreb" to "Boss CS-1 Compression Sustainer, treble switch on",
        "ClassicDistortion" to "ProCo Rat",
        "DingoTron" to "Mu-Tron III, down switch on",
        "FacialFuzz" to "Arbiter Fuzz Face",
        "FuzzPi" to "Electro-Harmonix Big Muff Pi",
        "JetFlanger" to "A/DA \"studio quiet\" Flanger",
        "KillerZ" to "Boss Metal Zone",
        "Line6BronzeMaster" to "Maestro Bass Brassmaster",
        "MultiHeadDelay" to "Roland RE-101 Space Echo",
        "OctaveFuzz" to "Tycobrahe Octavia",
        "OptoTremolo" to "Optical tremolo circuit in blackface Fender amps (such as '64 Deluxe Reverb)",
        "Phaser" to "MXR Phase 90",
        "RedComp" to "MXR Dyna Comp",
        "RotaryDrum" to "Fender Vibratone",
        "RotaryDrum_Horn" to "Leslie 145",
        "Screamer" to "Ibanez Tube Screamer",
        "SynthAnalog" to "Moog and ARP style synth filters",
        "SynthLead" to "Moog, ARP, and Sequential Circuits analog monophonic synth leads",
        "SynthString" to "ARP Solina String Ensemble and Elka Synthex",
        "TapeEcho" to "Maestro EP-3 Echoplex",
        "TubeDrive" to "Chandler Tube Driver",
        "TubeEcho" to "1963 Maestro EP-1",
        "UVibe" to "Uni-Vibe",
        "VettaComp" to "Vetta II (Line 6 flagship amp)",
        "VettaJuice" to "Vetta II (Line 6 flagship amp)",
    )

    private val WAHS = mapOf(
        "Chrome" to "Vox V847 (reissue of 1967 Vox V846)",
        "ChromeCustom" to "Modded Vox V847",
        "Colorful" to "Wah part of vintage Colorsound Wah-Fuzz",
        "Conductor" to "Maestro Boomerang",
        "Fassel" to "Cry Baby Super by Jen Electronics",
        "Line6Vetta" to "original PODxt/Vetta Wah model",
        "Throaty" to "RMC Real McCoy 1",
        "Weeper" to "Arbiter Cry Baby",
    )

    private val CABS = mapOf(
        "1x10Gibtone" to "1x10 Gibson",
        "1x12Blackface" to "1964 Fender Blackface Deluxe",
        "1x12Cali" to "Mesa/Boogie 1x12 (inferido pelo amp Cali)",
        "1x12ClassA" to "1960 Vox AC-15",
        "1x12Line6" to "Line 6 1x12",
        "1x12Tweed" to "1953 Fender Tweed Deluxe Reverb",
        "1x15Thunder" to "1x15 Supro '62 Thunderbolt",
        "1x6SuperO" to "Supro S6616",
        "1x8TinyTweed" to "Fender Tweed Champ (inferido pelo amp Tiny Tweed)",
        "2x12Blackface" to "1965 Fender Blackface Twin Reverb",
        "2x12ClassA" to "1967 Vox AC-30",
        "2x12ClassAFawn" to "Non Top Boost Vox AC-30",
        "2x12Jazz" to "1987 Roland JC-120",
        "2x12Line6" to "Line 6 2x12",
        "2x12Match" to "1995 Matchless Chieftain",
        "2x12Wishbook" to "Silvertone '67 Twin Twelve",
        "2x12ZenMaster" to "Budda Twinmaster 2x12 (inferido pelo amp Zen Master)",
        "2x2MiniT" to "2x2\" Fender Mini Twin",
        "4x10Line6" to "Line 6 4x10",
        "4x10Tweed" to "1959 Fender Bassman",
        "4x10TweedBMan" to "1959 Fender Bassman",
        "4x12BritT75" to "1978 Marshall with stock 70s",
        "4x12BritV30" to "1996 Marshall with Vintage 30s",
        "4x12Green20s" to "1967 Marshall Basketweave with Greenbacks",
        "4x12Green25s" to "1968 Marshall Basketweave with Greenbacks",
        "4x12Hiway100" to "Hiwatt DR-103 4x12 (inferido pelo amp Hiway 100)",
        "4x12Line6" to "Line 6 4x12",
        "4x12Solo100" to "Soldano SLO-100 4x12 (inferido pelo amp Solo 100)",
        "4x12Treadplate" to "4x12 Mesa/Boogie",
    )

    /** The original equipment behind [model] loaded in [block], or null when Line 6 lists none. */
    fun original(block: String, model: String?): String? {
        if (model == null) return null
        return when {
            block == "Amp" -> AMPS[model]
            block == "Wah" -> WAHS[model]
            block.startsWith("FX") -> EFFECTS[model]
            block == "StudioCab" || block == "LiveCab" -> {
                val tag = if (block == "StudioCab") "Studio" else "Live"
                CABS.keys.filter { model.startsWith(it + tag) }.maxByOrNull { it.length }?.let { CABS[it] }
            }
            else -> null
        }
    }

    /** Web address of an image search for [original], to look at the real equipment in the browser. */
    fun imageSearchUrl(original: String): String =
        "https://www.google.com/search?tbm=isch&q=" + java.net.URLEncoder.encode(original, "UTF-8")
}
