package com.vortex.mmorpg

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

/** Sound for the whole game (v7.2). Short effects go
 *  through SoundPool; the graveyard music and the
 *  howling wind loop through MediaPlayer so they can
 *  run forever.
 *  Everything is synthesized audio bundled in res/raw
 *  — no files to download, no network.
 *
 *  Effects: click, swing, hit, crit, bite, coin,
 *  potion, levelup, cast, heal, buy, error, dash, parry,
 *  death, hurt, player_death, teleport, crow, thunder,
 *  howl.
 *  Music: music_graveyard (32s loop). Ambience:
 *  ambient_wind (30s howling wind loop), plus a crow,
 *  a distant thunder, or a howl gust now and then. */
class SoundEngine(private val context: Context) {

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(10)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val sounds = HashMap<String, Int>()
    private var musicPlayer: MediaPlayer? = null
    private var windPlayer: MediaPlayer? = null

    /** Sound effects on/off. */
    var soundOn = true
    /** Music and wind on/off. */
    var musicOn = true

    /** Load every effect into the pool. Call once. */
    fun load() {
        val ids = mapOf(
            "click" to R.raw.sfx_click,
            "swing" to R.raw.sfx_swing,
            "hit" to R.raw.sfx_hit,
            "crit" to R.raw.sfx_crit,
            "bite" to R.raw.sfx_bite,
            "coin" to R.raw.sfx_coin,
            "potion" to R.raw.sfx_potion,
            "levelup" to R.raw.sfx_levelup,
            "cast" to R.raw.sfx_cast,
            "heal" to R.raw.sfx_heal,
            "buy" to R.raw.sfx_buy,
            "error" to R.raw.sfx_error,
            "dash" to R.raw.sfx_dash,
            "parry" to R.raw.sfx_parry,
            "death" to R.raw.sfx_death,
            "hurt" to R.raw.sfx_hurt,
            "player_death" to R.raw.sfx_player_death,
            "teleport" to R.raw.sfx_teleport,
            "crow" to R.raw.sfx_crow,
            "thunder" to R.raw.sfx_thunder,
            "howl" to R.raw.sfx_howl,
            "squeak" to R.raw.sfx_squeak,
            "rattle" to R.raw.sfx_rattle,
            "fireball" to R.raw.sfx_fireball,
            "twang" to R.raw.sfx_twang,
            "chitter" to R.raw.sfx_chitter,
            "gunshot" to R.raw.sfx_gunshot,
            "scream" to R.raw.sfx_scream   // v7.81 a hero dies
        )
        for ((name, res) in ids) {
            sounds[name] = soundPool.load(context, res, 1)
        }
    }

    /** Play one effect by name. Silent when sound is off. */
    fun play(name: String, volume: Float = 1f, rate: Float = 1f) {
        if (!soundOn) return
        val id = sounds[name] ?: return
        soundPool.play(id, volume, volume, 1, 0, rate)
    }

    /** Start the graveyard music loop. */
    fun startMusic() {
        if (!musicOn) return
        if (musicPlayer == null) {
            musicPlayer = MediaPlayer.create(context, R.raw.music_graveyard)
            musicPlayer?.isLooping = true
            musicPlayer?.setVolume(0.5f, 0.5f)
        }
        if (musicPlayer?.isPlaying != true) musicPlayer?.start()
    }

    /** Start the wind ambience loop. */
    fun startWind() {
        if (!musicOn) return
        if (windPlayer == null) {
            windPlayer = MediaPlayer.create(context, R.raw.ambient_wind)
            windPlayer?.isLooping = true
            windPlayer?.setVolume(0.35f, 0.35f)
        }
        if (windPlayer?.isPlaying != true) windPlayer?.start()
    }

    /** Start both loops (music + wind). */
    fun startAmbience() {
        startMusic()
        startWind()
    }

    /** Pause both loops. */
    fun pauseAmbience() {
        musicPlayer?.pause()
        windPlayer?.pause()
    }

    /** Resume both loops after a pause. */
    fun resumeAmbience() {
        if (!musicOn) return
        if (musicPlayer?.isPlaying != true) musicPlayer?.start()
        if (windPlayer?.isPlaying != true) windPlayer?.start()
    }

    /** Stop both loops and free the players. */
    fun stopAmbience() {
        musicPlayer?.stop()
        musicPlayer?.release()
        musicPlayer = null
        windPlayer?.stop()
        windPlayer?.release()
        windPlayer = null
    }

    fun release() {
        stopAmbience()
        soundPool.release()
    }
}
