#ifndef BW_SIGNED_DSP_CATALOG_H
#define BW_SIGNED_DSP_CATALOG_H

#include <stddef.h>

#ifdef __cplusplus
extern "C" {
#endif

// Each field carries a stock entry point with its own calling convention.
// Callers cast it to the matching engine function type before invoking it.
typedef void (*BWSignedDspFunction)(void);

typedef struct {
    BWSignedDspFunction mono_ctor;
    BWSignedDspFunction mono_dtor;
    BWSignedDspFunction ctor;
    BWSignedDspFunction dtor;
    BWSignedDspFunction start;
    BWSignedDspFunction stop;
    BWSignedDspFunction mono_sizeof;
    BWSignedDspFunction sizeof_;
    BWSignedDspFunction process;
    BWSignedDspFunction reset;
    BWSignedDspFunction init_value_outports;
    BWSignedDspFunction static_init;
    BWSignedDspFunction static_deinit;
} BWSignedDspSymbols;

// Hash the exact compiler-emitted UTF-8 bytes. Exclude any terminating NUL.
// A miss returns NULL. A hit returns a descriptor with static lifetime.
const BWSignedDspSymbols *BWSignedDspLookup(const void *ir, size_t ir_size);

#ifdef __cplusplus
}
#endif

#endif
