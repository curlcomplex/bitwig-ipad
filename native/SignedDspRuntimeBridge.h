#ifndef BW_SIGNED_DSP_RUNTIME_BRIDGE_H
#define BW_SIGNED_DSP_RUNTIME_BRIDGE_H

#include "SignedDspCatalog.h"

#ifdef __cplusplus
extern "C" {
#endif

// Called on a compiler worker. Returned descriptors remain valid until engine exit.
const BWSignedDspSymbols *BWSignedDspRuntimeLookup(
    const void *ir, size_t ir_size, char *error, size_t error_size);

#ifdef __cplusplus
}
#endif

#endif
