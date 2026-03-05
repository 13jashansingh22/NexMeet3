package com.jashanpreet.nexmeet

import android.content.Context
import kotlin.math.sqrt

enum class VoiceEmotion {
    HAPPY,
    SAD,
    ENERGETIC,
    CALM,
    EXCITED,
    NEUTRAL,
    ANGRY,
    CONFUSED
}

enum class HumanNature {
    INTROVERTED,
    EXTROVERTED,
    CREATIVE,
    ANALYTICAL,
    EMPATHETIC,
    ASSERTIVE,
    PLAYFUL,
    SERIOUS,
    NEUTRAL
}

data class VoiceProfile(
    val voiceEmotion: VoiceEmotion,
    val humanNature: HumanNature,
    val pitchLevel: Float,
    val energyLevel: Float,
    val speakingRate: Float,
    val confidenceScore: Float
)

class VoiceEmotionDetector(private val context: Context) {

    fun analyzeVoiceCharacteristics(
        pitchData: FloatArray,
        energyData: FloatArray,
        frequencyData: FloatArray
    ): VoiceProfile {

        val avgPitch = pitchData.average().toFloat()
        val avgEnergy = energyData.average().toFloat()
        val avgFrequency = frequencyData.average().toFloat()

        val pitchLevel = normalizePitch(avgPitch)
        val energyLevel = normalizeEnergy(avgEnergy)
        val speakingRate = calculateSpeakingRate(pitchData)

        val voiceEmotion = detectVoiceEmotion(
            pitchLevel,
            energyLevel,
            speakingRate
        )

        val humanNature = detectHumanNature(
            voiceEmotion,
            pitchLevel,
            energyLevel
        )

        val confidence = calculateConfidence(
            pitchData,
            energyData
        )

        return VoiceProfile(
            voiceEmotion,
            humanNature,
            pitchLevel,
            energyLevel,
            speakingRate,
            confidence
        )
    }

    private fun normalizePitch(pitch: Float): Float {

        val minPitch = 80f
        val maxPitch = 300f

        return (
                (pitch - minPitch) /
                        (maxPitch - minPitch) * 100
                ).coerceIn(0f,100f)

    }

    private fun normalizeEnergy(energy: Float): Float {

        return (energy * 100).coerceIn(0f,100f)

    }

    private fun calculateSpeakingRate(
        pitchData: FloatArray
    ): Float {

        if(pitchData.size < 2)
            return 50f

        var variance = 0f

        for(i in 1 until pitchData.size){

            variance +=
                (pitchData[i] - pitchData[i-1])
                    .coerceAtMost(10f)

        }

        variance /= (pitchData.size - 1)

        return (variance / 10 * 100)
            .coerceIn(0f,100f)

    }

    private fun detectVoiceEmotion(
        pitchLevel: Float,
        energyLevel: Float,
        speakingRate: Float
    ): VoiceEmotion {

        return when{

            pitchLevel > 60 &&
                    energyLevel > 50 &&
                    speakingRate < 60 ->
                VoiceEmotion.HAPPY

            pitchLevel < 40 &&
                    energyLevel < 50 &&
                    speakingRate < 40 ->
                VoiceEmotion.SAD

            pitchLevel > 70 &&
                    energyLevel > 70 &&
                    speakingRate > 70 ->
                VoiceEmotion.EXCITED

            pitchLevel in 40f..60f &&
                    energyLevel < 60 &&
                    speakingRate < 50 ->
                VoiceEmotion.CALM

            pitchLevel < 60 &&
                    energyLevel > 75 &&
                    speakingRate > 65 ->
                VoiceEmotion.ANGRY

            pitchLevel in 30f..70f &&
                    energyLevel < 40 &&
                    speakingRate < 45 ->
                VoiceEmotion.CONFUSED

            energyLevel > 70 &&
                    speakingRate > 60 ->
                VoiceEmotion.ENERGETIC

            else ->
                VoiceEmotion.NEUTRAL
        }

    }

    private fun detectHumanNature(
        emotion: VoiceEmotion,
        pitchLevel: Float,
        energyLevel: Float
    ): HumanNature {

        return when{

            emotion in listOf(
                VoiceEmotion.CALM,
                VoiceEmotion.CONFUSED
            ) && energyLevel < 50 ->
                HumanNature.INTROVERTED

            emotion in listOf(
                VoiceEmotion.EXCITED,
                VoiceEmotion.ENERGETIC
            ) && energyLevel > 65 ->
                HumanNature.EXTROVERTED

            emotion in listOf(
                VoiceEmotion.HAPPY,
                VoiceEmotion.EXCITED
            ) && pitchLevel > 50 ->
                HumanNature.CREATIVE

            emotion == VoiceEmotion.NEUTRAL &&
                    energyLevel in 40f..60f ->
                HumanNature.ANALYTICAL

            emotion in listOf(
                VoiceEmotion.CALM,
                VoiceEmotion.HAPPY
            ) && energyLevel in 45f..65f ->
                HumanNature.EMPATHETIC

            emotion in listOf(
                VoiceEmotion.EXCITED,
                VoiceEmotion.ENERGETIC
            ) && energyLevel > 70 ->
                HumanNature.ASSERTIVE

            emotion in listOf(
                VoiceEmotion.HAPPY,
                VoiceEmotion.EXCITED
            ) ->
                HumanNature.PLAYFUL

            emotion in listOf(
                VoiceEmotion.CALM,
                VoiceEmotion.NEUTRAL
            ) && energyLevel < 50 ->
                HumanNature.SERIOUS

            else ->
                HumanNature.NEUTRAL

        }

    }

    private fun calculateConfidence(
        pitchData: FloatArray,
        energyData: FloatArray
    ): Float {

        if(
            pitchData.isEmpty() ||
            energyData.isEmpty()
        ) return 0f

        val pitchVariance =
            calculateVariance(pitchData)

        val energyVariance =
            calculateVariance(energyData)

        val avgVariance =
            (pitchVariance + energyVariance) / 2

        return (100 - avgVariance)
            .coerceIn(0f,100f)

    }

    private fun calculateVariance(
        data: FloatArray
    ): Float {

        if(data.isEmpty())
            return 0f

        val mean = data.average().toFloat()

        var variance = 0f

        for(value in data){

            variance +=
                (value - mean) *
                        (value - mean)

        }

        val result =
            sqrt((variance / data.size).toDouble())

        return (result * 10)
            .toFloat()
            .coerceIn(0f,100f)

    }

}