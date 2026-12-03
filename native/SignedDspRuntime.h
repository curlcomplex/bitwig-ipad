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
typedef void *(*BWDspExternDataHelper)(const void *resource_id, uint64_t length);

// Optional stock engine helpers shared by catalog and interpreted DSP.
bool BWDspProgramRegisterFirHelper(BWDspFirHelper helper);
bool BWDspProgramRegisterExternDataHelper(BWDspExternDataHelper helper);
bool BWDspProgramHasFirHelper(void);
bool BWDspProgramHasExternDataHelper(void);
float nitro_fir_lookup_mono(int32_t sub_sample_position, float *buffer, int32_t offset);
void *nitro_extern_data(const void *resource_id, uint64_t length);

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
