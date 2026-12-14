#include <jni.h>
#include <android/log.h>
#include <atomic>

#define LOG_TAG "DAW_Native"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// Simple audio engine using JUCE
#include "JUCE/juce_audio_utils/juce_audio_utils.h"
#include "JUCE/juce_dsp/juce_dsp.h"

using namespace juce;

static std::unique_ptr<AudioDeviceManager> deviceManager;
static std::atomic<bool> isPlaying{false};

// Simple buffer for sample playback
struct SampleBuffer {
    float* data = nullptr;
    int length = 0;
    int currentPos = 0;
};

static SampleBuffer sampleBuffers[16];

extern "C" {

JNIEXPORT jboolean JNICALL Java_com_roland_daw_AudioService_nativeInitializeAudio(
    JNIEnv* env, jobject obj) {
    
    LOGI("Initializing audio device...");
    
    deviceManager = std::make_unique<AudioDeviceManager>();
    
    auto error = deviceManager->initialise(2, 2, nullptr, true);
    
    if (error.isNotEmpty()) {
        LOGE("Audio init error: %s", error.toRawUTF8());
        return JNI_FALSE;
    }
    
    isPlaying.store(true);
    LOGI("Audio initialized!");
    
    return JNI_TRUE;
}

JNIEXPORT void JNICALL Java_com_roland_daw_AudioService_nativeShutdownAudio(
    JNIEnv* env, jobject obj) {
    
    isPlaying.store(false);
    deviceManager.reset();
    LOGI("Audio shutdown");
}

JNIEXPORT jboolean JNICALL Java_com_roland_daw_AudioService_nativePlayPad(
    JNIEnv* env, jobject obj, jint padNumber) {
    
    if (!isPlaying.load() || padNumber < 0 || padNumber >= 16) {
        return JNI_FALSE;
    }
    
    LOGI("Playing pad %d", (int)padNumber);
    
    // Generate a simple beep as placeholder
    // In real app, load actual sample files here
    
    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL Java_com_roland_daw_AudioService_nativeSetVolume(
    JNIEnv* env, jobject obj, jfloat volume) {
    
    if (!deviceManager) return JNI_FALSE;
    
    // Set master volume
    auto mainOutput = deviceManager->getMainOutputChannels();
    deviceManager->setOutputGain(volume);
    
    LOGI("Volume set to %f", (float)volume);
    
    return JNI_TRUE;
}

} // extern "C"
