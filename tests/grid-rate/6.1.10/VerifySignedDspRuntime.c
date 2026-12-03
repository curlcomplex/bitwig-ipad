#include "SignedDspRuntimeBridge.h"
#include "SignedDspRuntime.h"

#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

extern const BWSignedDspSymbols *BWSignedDspLookupForEngine(
    const void *ir, size_t ir_size, const char *key, size_t key_size);

// This test catalog deliberately has no native entry for the live variant.
const BWSignedDspSymbols *BWSignedDspLookup(const void *ir, size_t ir_size) {
    (void)ir;
    (void)ir_size;
    return NULL;
}

#define FIXTURE_START \
    "source_filename = \"live-grid-smoke\"\n" \
    "%State = type { %Prefix, float }\n" \
    "%Prefix = type { [4 x %Element] }\n" \
    "%Element = type { float }\n" \
    "%Audio = type { <4 x float>* }\n" \
    "@resource = private constant [5 x i8] c\"gain\\00\"\n" \
    "declare i8* @nitro_extern_data(i8*, i64)\n" \
    "define external i64 @__NCLiveSmoke_sizeof()\n{\n" \
    "%1 = getelementptr %State, %State* null, i32 1\n" \
    "%2 = ptrtoint %State* %1 to i64\n" \
    "ret i64 %2\n}\n" \
    "define external void @__NCLiveSmoke_ctor(%State* %state, i8* %mono, i8* %shared)\n{\n" \
    "%1 = getelementptr %State, %State* %state, i32 0, i32 1\n" \
    "%2 = getelementptr [5 x i8], [5 x i8]* @resource, i32 0, i32 0\n" \
    "%3 = call i8* @nitro_extern_data(i8* %2, i64 4)\n" \
    "%4 = bitcast i8* %3 to i32*\n" \
    "%5 = load i32, i32* %4\n" \
    "%6 = sdiv i32 %5, 4\n" \
    "%7 = sitofp i32 %6 to float\n" \
    "store float %7, float* %1\n" \
    "ret void\n}\n" \
    "define external void @__NCLiveSmoke_dtor(%State* %state)\n{\nret void\n}\n" \
    "define external i32 @__NCLiveSmoke_process(%State* %state, %Audio* %in, i64 %flags, " \
    "%Audio* %out, i64* %outFlags, i8* %events, i8* %outEvents)\n{\n" \
    "%1 = getelementptr %Audio, %Audio* %in, i32 0, i32 0\n" \
    "%2 = load <4 x float>*, <4 x float>** %1\n" \
    "%3 = load <4 x float>, <4 x float>* %2\n" \
    "%4 = getelementptr %State, %State* %state, i32 0, i32 1\n" \
    "%5 = load float, float* %4\n"

#define FIXTURE_END \
    "%6 = insertelement <4 x float> zeroinitializer, float %5, i32 0\n" \
    "%7 = shufflevector <4 x float> %6, <4 x float> zeroinitializer, <4 x i32> zeroinitializer\n" \
    "%8 = fmul <4 x float> %3, %7\n" \
    "%9 = getelementptr %Audio, %Audio* %out, i32 0, i32 0\n" \
    "%10 = load <4 x float>*, <4 x float>** %9\n" \
    "store <4 x float> %8, <4 x float>* %10\n" \
    "store i64 0, i64* %outFlags\n" \
    "ret i32 2\n}\n"

static const char supported[] = FIXTURE_START
    "call void @nitro_dbg_print_int(i32 -42)\n"
    "call void @nitro_dbg_print_endl()\n"
    FIXTURE_END
    "declare void @nitro_dbg_print_int(i32)\n"
    "declare void @nitro_dbg_print_endl()\n";
static const char missing[] = FIXTURE_START
    "%fir = call float @nitro_fir_lookup_mono(i32 0, float* %4, i32 0)\n"
    FIXTURE_END
    "declare float @nitro_fir_lookup_mono(i32 %position, float* %buffer, i32 %offset)\n";

static void *load_resource(const void *resource_id, uint64_t length) {
    static int32_t gain = -9;
    if (length != sizeof(gain) || strcmp(resource_id, "gain"))
        abort();
    return &gain;
}

int main(void) {
    const char key[] = "signed-runtime-smoke";
    char reason[256] = {0};
    if (BWSignedDspRuntimeLookup(supported, sizeof(supported) - 1, reason, sizeof(reason)) ||
        !strstr(reason, "nitro_extern_data") || !BWDspProgramRegisterExternDataHelper(load_resource)) {
        fprintf(stderr, "DSP asset resolver check failed: %s\n", reason);
        return EXIT_FAILURE;
    }
    const BWSignedDspSymbols *dsp = BWSignedDspLookupForEngine(
        supported, sizeof(supported) - 1, key, sizeof(key) - 1);
    _Alignas(32) float state[5] = {0};
    if (!dsp || ((uint64_t (*)(void))dsp->sizeof_)() != sizeof(state)) {
        fputs("Noncatalogued DSP did not bind with the expected state size\n", stderr);
        return EXIT_FAILURE;
    }
    _Alignas(32) float input[] = {1, -2, 3.5f, 0};
    _Alignas(32) float output[4] = {0};
    float *in = input, *out = output;
    uint64_t out_flags = UINT64_MAX;
    ((void (*)(void *, void *, void *))dsp->ctor)(&state, NULL, NULL);
    int32_t result = ((int32_t (*)(void *, const void *, uint64_t, void *, uint64_t *,
                                  const void *, void *))dsp->process)(
        &state, &in, 0, &out, &out_flags, NULL, NULL);
    ((void (*)(void *))dsp->dtor)(&state);

    const float expected[] = {-2, 4, -7, -0.0f};
    if (result != 2 || out_flags != 0 || memcmp(output, expected, sizeof(expected))) {
        fputs("Live DSP output differed from expected samples\n", stderr);
        return EXIT_FAILURE;
    }

    if (BWSignedDspRuntimeLookup(missing, sizeof(missing) - 1, reason, sizeof(reason)) ||
        !strstr(reason, "nitro_fir_lookup_mono")) {
        fprintf(stderr, "Unavailable DSP dependency was not rejected: %s\n", reason);
        return EXIT_FAILURE;
    }
    puts("Live DSP fallback rendered the expected PCM and rejected an unavailable dependency");
    return EXIT_SUCCESS;
}
