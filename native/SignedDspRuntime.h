#ifndef BW_SIGNED_DSP_RUNTIME_H
#define BW_SIGNED_DSP_RUNTIME_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

typedef struct BWDspProgram BWDspProgram;
typedef struct BWDspEntry BWDspEntry;
typedef float (*BWDspFirHelper)(int32_t sub_sample_position, float *buffer, int32_t offset);

// Optional signed engine helper for programs that call nitro_fir_lookup_mono.
bool BWDspProgramRegisterFirHelper(BWDspFirHelper helper);

BWDspProgram *BWDspProgramCreate(const void *ir, size_t ir_size, char *error, size_t error_size);
void BWDspProgramDestroy(BWDspProgram *program);
const BWDspEntry *BWDspProgramResolve(const BWDspProgram *program, const char *entry);
bool BWDspProgramCheckEntry(const BWDspEntry *entry, const char *signature);

// The native callback ABI is represented by raw scalar bits and pointer values.
bool BWDspProgramCall(BWDspProgram *program, const BWDspEntry *entry,
                      const uint64_t *arguments, size_t argument_count, uint64_t *result);

#ifdef __cplusplus
}
#endif

#endif
