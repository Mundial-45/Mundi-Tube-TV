#include <jni.h>
#include "rnnoise.h"

#define JNI_METHOD(x) Java_com_google_android_exoplayer2_audio_SpeechFocus_##x
JNIEXPORT jint JNICALL JNI_METHOD(bytes)(JNIEnv *env, jclass type) {
    return rnnoise_get_size();
}
JNIEXPORT void JNICALL JNI_METHOD(start)(JNIEnv *env, jclass type, jobject state) {
    rnnoise_init((*env)->GetDirectBufferAddress(env,state));
}
JNIEXPORT void JNICALL JNI_METHOD(infer)(JNIEnv *env, jclass type, jobject state, jfloatArray audio) {
    float x[480], y[480];
    (*env)->GetFloatArrayRegion(env,audio,0,480,x);
    rnnoise_process_frame((*env)->GetDirectBufferAddress(env,state),y,x);
    (*env)->SetFloatArrayRegion(env,audio,0,480,y);
}
